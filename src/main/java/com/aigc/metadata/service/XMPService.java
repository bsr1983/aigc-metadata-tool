package com.aigc.metadata.service;

import com.aigc.metadata.model.AIGCMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;

/**
 * XMP metadata service for writing AIGC metadata to images
 */
public class XMPService {
    private static final Logger logger = LoggerFactory.getLogger(XMPService.class);
    
    // TC260 AIGC namespace
    private static final String AIGC_NAMESPACE_URI = "http://www.tc260.org.cn/aigc/1.0/";
    private static final String AIGC_NAMESPACE_PREFIX = "TC260";
    private static final String RDF_NAMESPACE = "http://www.w3.org/1999/02/22-rdf-syntax-ns#";
    private static final String XMP_NAMESPACE = "adobe:ns:meta/";
    
    /**
     * Write AIGC metadata to image file
     * 
     * @param imageFile Image file to process
     * @param metadata AIGC metadata to write
     * @return true if successful, false otherwise
     */
    public boolean writeAIGCMetadata(File imageFile, AIGCMetadata metadata) {
        if (!imageFile.exists() || !imageFile.isFile()) {
            logger.error("File not found: {}", imageFile.getAbsolutePath());
            return false;
        }
        
        try {
            // Detect actual file format instead of relying solely on extension
            String actualFormat = detectImageFormat(imageFile);
            
            if (actualFormat == null) {
                logger.warn("Cannot detect image format for: {}. Skipping.", imageFile.getName());
                return false;
            }
            
            logger.debug("Detected format: {} for file: {}", actualFormat, imageFile.getName());
            
            if ("jpeg".equalsIgnoreCase(actualFormat) || "jpg".equalsIgnoreCase(actualFormat)) {
                return writeMetadataToJPEG(imageFile, metadata);
            } else if ("png".equalsIgnoreCase(actualFormat)) {
                return writeMetadataToPNG(imageFile, metadata);
            } else {
                logger.warn("Unsupported file format: {}. Skipping.", actualFormat);
                return false;
            }
        } catch (Exception e) {
            logger.error("Failed to write metadata to {}: {}", imageFile.getAbsolutePath(), e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Detect actual image format by reading file content
     * 
     * @param imageFile Image file to detect
     * @return Format name (jpeg, png, etc.) or null if cannot detect
     */
    private String detectImageFormat(File imageFile) {
        try (ImageInputStream iis = ImageIO.createImageInputStream(imageFile)) {
            if (iis == null) {
                return null;
            }
            
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                String format = reader.getFormatName();
                reader.dispose();
                return format;
            }
        } catch (IOException e) {
            logger.debug("Failed to detect image format: {}", e.getMessage());
        }
        return null;
    }
    
    /**
     * Write metadata to JPEG file
     */
    private boolean writeMetadataToJPEG(File imageFile, AIGCMetadata metadata) throws Exception {
        // Read the image
        BufferedImage image = ImageIO.read(imageFile);
        if (image == null) {
            logger.error("Failed to read image: {}", imageFile.getAbsolutePath());
            return false;
        }
        
        // Create XMP packet
        String xmpPacket = createXMPPacket(metadata);
        
        // Get JPEG writer
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
        if (!writers.hasNext()) {
            logger.error("No JPEG writer found");
            return false;
        }
        
        ImageWriter writer = writers.next();
        
        // Read existing metadata
        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("jpeg");
        ImageReader reader = readers.next();
        
        try (ImageInputStream iis = ImageIO.createImageInputStream(imageFile)) {
            reader.setInput(iis);
            IIOMetadata imageMetadata = reader.getImageMetadata(0);
            
            // Inject XMP into metadata
            injectXMPIntoMetadata(imageMetadata, xmpPacket);
            
            // Write image with new metadata
            try (ImageOutputStream ios = ImageIO.createImageOutputStream(imageFile)) {
                writer.setOutput(ios);
                IIOImage iioImage = new IIOImage(image, null, imageMetadata);
                writer.write(null, iioImage, null);
            }
            
            logger.info("Successfully wrote AIGC metadata to JPEG: {}", imageFile.getAbsolutePath());
            return true;
            
        } finally {
            reader.dispose();
            writer.dispose();
        }
    }
    
    /**
     * Write metadata to PNG file
     */
    private boolean writeMetadataToPNG(File imageFile, AIGCMetadata metadata) throws Exception {
        // Read the image
        BufferedImage image = ImageIO.read(imageFile);
        if (image == null) {
            logger.error("Failed to read image: {}", imageFile.getAbsolutePath());
            return false;
        }
        
        // Create XMP packet
        String xmpPacket = createXMPPacket(metadata);
        
        // Get PNG writer
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("png");
        if (!writers.hasNext()) {
            logger.error("No PNG writer found");
            return false;
        }
        
        ImageWriter writer = writers.next();
        
        try {
            // Create new metadata
            IIOMetadata imageMetadata = writer.getDefaultImageMetadata(
                new javax.imageio.ImageTypeSpecifier(image), null);
            
            // Inject XMP into metadata
            injectXMPIntoPNGMetadata(imageMetadata, xmpPacket);
            
            // Write image with new metadata
            try (ImageOutputStream ios = ImageIO.createImageOutputStream(imageFile)) {
                writer.setOutput(ios);
                IIOImage iioImage = new IIOImage(image, null, imageMetadata);
                writer.write(null, iioImage, null);
            }
            
            logger.info("Successfully wrote AIGC metadata to PNG: {}", imageFile.getAbsolutePath());
            return true;
            
        } finally {
            writer.dispose();
        }
    }
    
    /**
     * Create XMP packet with AIGC metadata
     */
    private String createXMPPacket(AIGCMetadata metadata) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();
        
        // Create xmpmeta root element
        Element xmpmeta = doc.createElementNS(XMP_NAMESPACE, "x:xmpmeta");
        xmpmeta.setAttribute("xmlns:x", XMP_NAMESPACE);
        doc.appendChild(xmpmeta);
        
        // Create RDF element
        Element rdf = doc.createElementNS(RDF_NAMESPACE, "rdf:RDF");
        rdf.setAttribute("xmlns:rdf", RDF_NAMESPACE);
        rdf.setAttribute("xmlns:" + AIGC_NAMESPACE_PREFIX, AIGC_NAMESPACE_URI);
        xmpmeta.appendChild(rdf);
        
        // Create Description element
        Element description = doc.createElementNS(RDF_NAMESPACE, "rdf:Description");
        description.setAttribute("rdf:about", "");
        rdf.appendChild(description);
        
        // Add AIGC property with JSON content
        Element aigcElement = doc.createElementNS(AIGC_NAMESPACE_URI, AIGC_NAMESPACE_PREFIX + ":AIGC");
        aigcElement.setTextContent(metadata.toCompactJson());
        description.appendChild(aigcElement);
        
        // Serialize to string
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(javax.xml.transform.OutputKeys.OMIT_XML_DECLARATION, "yes");
        transformer.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(javax.xml.transform.OutputKeys.ENCODING, "UTF-8");
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        transformer.transform(new DOMSource(doc), new StreamResult(baos));
        
        String xmpContent = baos.toString("UTF-8");
        
        // Wrap in XMP packet
        return "<?xpacket begin=\"\ufeff\" id=\"W5M0MpCehiHzreSzNTczkc9d\"?>\n" +
               xmpContent +
               "\n<?xpacket end=\"w\"?>";
    }
    
    /**
     * Inject XMP packet into JPEG metadata
     */
    private void injectXMPIntoMetadata(IIOMetadata metadata, String xmpPacket) throws IOException {
        String formatName = "javax_imageio_jpeg_image_1.0";
        
        // Get metadata as tree
        IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree(formatName);
        
        // Remove existing XMP if present
        removeExistingXMP(root);
        
        // Create unknown tag for XMP (marker 0xE1 - APP1)
        IIOMetadataNode markerSequence = getOrCreateNode(root, "markerSequence");
        IIOMetadataNode unknown = new IIOMetadataNode("unknown");
        unknown.setAttribute("MarkerTag", "225"); // 0xE1 = 225
        
        // XMP packet with namespace identifier
        String xmpData = "http://ns.adobe.com/xap/1.0/\0" + xmpPacket;
        unknown.setUserObject(xmpData.getBytes("UTF-8"));
        
        markerSequence.appendChild(unknown);
        
        // Merge back to metadata
        metadata.mergeTree(formatName, root);
    }
    
    /**
     * Inject XMP packet into PNG metadata
     */
    private void injectXMPIntoPNGMetadata(IIOMetadata metadata, String xmpPacket) throws IOException {
        String formatName = "javax_imageio_png_1.0";
        
        // Get metadata as tree
        IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree(formatName);
        
        // Remove existing XMP if present
        removeExistingPNGXMP(root);
        
        // Create iTXt node for XMP (supports UTF-8, unlike tEXt)
        IIOMetadataNode iTXt = getOrCreateNode(root, "iTXt");
        IIOMetadataNode iTXtEntry = new IIOMetadataNode("iTXtEntry");
        iTXtEntry.setAttribute("keyword", "XML:com.adobe.xmp");
        iTXtEntry.setAttribute("compressionFlag", "FALSE");
        iTXtEntry.setAttribute("compressionMethod", "0");
        iTXtEntry.setAttribute("languageTag", "");
        iTXtEntry.setAttribute("translatedKeyword", "");
        iTXtEntry.setAttribute("text", xmpPacket);
        
        iTXt.appendChild(iTXtEntry);
        
        // Merge back to metadata
        metadata.mergeTree(formatName, root);
    }
    
    /**
     * Remove existing XMP data from JPEG metadata
     */
    private void removeExistingXMP(IIOMetadataNode root) {
        IIOMetadataNode markerSequence = findChildNode(root, "markerSequence");
        if (markerSequence != null) {
            for (int i = markerSequence.getLength() - 1; i >= 0; i--) {
                IIOMetadataNode node = (IIOMetadataNode) markerSequence.item(i);
                if ("unknown".equals(node.getNodeName())) {
                    String markerTag = node.getAttribute("MarkerTag");
                    if ("225".equals(markerTag)) { // APP1 marker
                        try {
                            byte[] data = (byte[]) node.getUserObject();
                            if (data != null) {
                                String dataStr = new String(data, "UTF-8");
                                if (dataStr.startsWith("http://ns.adobe.com/xap/1.0/")) {
                                    markerSequence.removeChild(node);
                                }
                            }
                        } catch (Exception e) {
                            // Ignore
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Remove existing XMP data from PNG metadata
     */
    private void removeExistingPNGXMP(IIOMetadataNode root) {
        // Remove from tEXt (legacy)
        IIOMetadataNode text = findChildNode(root, "tEXt");
        if (text != null) {
            for (int i = text.getLength() - 1; i >= 0; i--) {
                IIOMetadataNode node = (IIOMetadataNode) text.item(i);
                if ("tEXtEntry".equals(node.getNodeName())) {
                    String keyword = node.getAttribute("keyword");
                    if ("XML:com.adobe.xmp".equals(keyword)) {
                        text.removeChild(node);
                    }
                }
            }
        }
        
        // Remove from iTXt (UTF-8 support)
        IIOMetadataNode iTXt = findChildNode(root, "iTXt");
        if (iTXt != null) {
            for (int i = iTXt.getLength() - 1; i >= 0; i--) {
                IIOMetadataNode node = (IIOMetadataNode) iTXt.item(i);
                if ("iTXtEntry".equals(node.getNodeName())) {
                    String keyword = node.getAttribute("keyword");
                    if ("XML:com.adobe.xmp".equals(keyword)) {
                        iTXt.removeChild(node);
                    }
                }
            }
        }
    }
    
    /**
     * Get or create child node
     */
    private IIOMetadataNode getOrCreateNode(IIOMetadataNode parent, String nodeName) {
        IIOMetadataNode node = findChildNode(parent, nodeName);
        if (node == null) {
            node = new IIOMetadataNode(nodeName);
            parent.appendChild(node);
        }
        return node;
    }
    
    /**
     * Find child node by name
     */
    private IIOMetadataNode findChildNode(IIOMetadataNode parent, String nodeName) {
        for (int i = 0; i < parent.getLength(); i++) {
            if (parent.item(i).getNodeName().equals(nodeName)) {
                return (IIOMetadataNode) parent.item(i);
            }
        }
        return null;
    }
}
