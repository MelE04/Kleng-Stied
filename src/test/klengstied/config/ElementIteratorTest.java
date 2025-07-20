package test.klengstied.config;

import java.io.StringReader;
import java.util.NoSuchElementException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import klengstied.config.ElementIterator;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import org.xml.sax.InputSource;

import test.klengstied.TestCase;

/**
 * Test class for {@link ElementIterator}.
 * Verifies the correct iteration over XML elements while skipping non-element nodes.
 */
public class ElementIteratorTest extends TestCase {
    
    private Document testDoc;
    
    public ElementIteratorTest() {
        super("ElementIterator Test");
    }
    
    @Override
    protected void setUp() {
        try {
            // Create a test XML document
            String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                        "<root>" +
                        "  <element1>Text</element1>" +
                        "  <!-- Comment -->" +
                        "  <element2 attr=\"value\">" +
                        "    <nested>Nested text</nested>" +
                        "  </element2>" +
                        "  <element3/>" +
                        "  Text node" +
                        "</root>";
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            testDoc = builder.parse(new InputSource(new StringReader(xml)));
        } catch (Exception e) {
            throw new RuntimeException("Failed to set up test document", e);
        }
    }
    
    @Override
    public boolean run() {
        System.out.println("Testing ElementIterator functionality...");
        
        try {
            System.out.println("  - Testing hasNext() with elements...");
            testHasNextWithElements();
            
            System.out.println("  - Testing hasNext() with empty list...");
            testHasNextWithEmptyList();
            
            System.out.println("  - Testing next() with elements...");
            testNextWithElements();
            
            System.out.println("  - Testing next() exception handling...");
            testNextThrowsException();
            
            System.out.println("  - Testing with mixed content...");
            testMixedContent();
            
            System.out.println("  - Testing with empty elements...");
            testEmptyElement();
            
            System.out.println("[PASSED] All ElementIterator tests completed successfully");
            return true;
        } catch (Exception e) {
            fail(e.getMessage());
            return false;
        }
    }
    
    private void testHasNextWithElements() {
        incrementTotalTests();
        NodeList nodeList = testDoc.getDocumentElement().getChildNodes();
        ElementIterator iterator = new ElementIterator(nodeList);
        
        if (!iterator.hasNext()) {
            fail("Should have next element");
        }
        incrementPassedTests();
    }
    
    private void testHasNextWithEmptyList() {
        incrementTotalTests();
        NodeList emptyList = testDoc.createDocumentFragment().getChildNodes();
        ElementIterator iterator = new ElementIterator(emptyList);
        
        if (iterator.hasNext()) {
            fail("Should not have next element for empty list");
        }
        incrementPassedTests();
    }
    
    private void testNextWithElements() {
        incrementTotalTests();
        NodeList nodeList = testDoc.getDocumentElement().getChildNodes();
        ElementIterator iterator = new ElementIterator(nodeList);
        
        // First element
        if (!iterator.hasNext()) {
            fail("Expected element1 but no elements found");
        }
        Element element1 = iterator.next();
        if (!"element1".equals(element1.getTagName())) {
            fail("Expected element1 but got " + element1.getTagName());
        }
        
        // Second element (should skip comment)
        if (!iterator.hasNext()) {
            fail("Expected element2 but no more elements found");
        }
        Element element2 = iterator.next();
        if (!"element2".equals(element2.getTagName())) {
            fail("Expected element2 but got " + element2.getTagName());
        }
        
        // Third element (self-closing)
        if (!iterator.hasNext()) {
            fail("Expected element3 but no more elements found");
        }
        Element element3 = iterator.next();
        if (!"element3".equals(element3.getTagName())) {
            fail("Expected element3 but got " + element3.getTagName());
        }
        
        // No more elements
        if (iterator.hasNext()) {
            fail("Expected no more elements but hasNext() returned true");
        }
        incrementPassedTests();
    }
    
    private void testNextThrowsException() {
        incrementTotalTests();
        NodeList emptyList = testDoc.createDocumentFragment().getChildNodes();
        ElementIterator iterator = new ElementIterator(emptyList);
        
        try {
            iterator.next();
            fail("Should throw NoSuchElementException when no more elements");
        } catch (NoSuchElementException e) {
            incrementPassedTests();
        } catch (Exception e) {
            fail("Expected NoSuchElementException but got " + e.getClass().getName());
        }
    }
    
    private void testMixedContent() {
        incrementTotalTests();
        NodeList nodeList = testDoc.getElementsByTagName("element2").item(0).getChildNodes();
        ElementIterator iterator = new ElementIterator(nodeList);
        
        // Should find one nested element and skip any text nodes
        if (!iterator.hasNext()) {
            fail("Expected nested element but none found");
        }
        Element nested = iterator.next();
        if (!"nested".equals(nested.getTagName())) {
            fail("Expected 'nested' element but got " + nested.getTagName());
        }
        if (iterator.hasNext()) {
            fail("Expected no more elements but hasNext() returned true");
        }
        incrementPassedTests();
    }
    
    private void testEmptyElement() {
        incrementTotalTests();
        NodeList nodeList = testDoc.getElementsByTagName("element3");
        ElementIterator iterator = new ElementIterator(nodeList);
        
        // Should handle self-closing elements correctly
        if (!iterator.hasNext()) {
            fail("Expected element3 but no elements found");
        }
        Element element = iterator.next();
        if (!"element3".equals(element.getTagName())) {
            fail("Expected element3 but got " + element.getTagName());
        }
        if (iterator.hasNext()) {
            fail("Expected no more elements but hasNext() returned true");
        }
        incrementPassedTests();
    }
}
