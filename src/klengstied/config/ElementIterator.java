package klengstied.config;

import java.util.Iterator;
import java.util.NoSuchElementException;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * An iterator that iterates over elements of type {@link Element} in an XML {@link NodeList}.
 * It skips non-element nodes such as text or comment nodes.
 *
 * @author Alexander Vorwerk
 */
public class ElementIterator implements Iterator<Element> {

    /**
     * The next element to be returned by the iterator
     */
    private Element next;

    /**
     * The list of elements to iterate over
     */
    private NodeList list;

    /**
     * The current index in the list
     */
    private int currentIndex;

    /**
     * Constructs an ElementIterator for the provided {@link NodeList}.
     *
     * @param list the NodeList to iterate over
     */
    public ElementIterator(NodeList list) {
        if (list == null) {
            throw new IllegalArgumentException("NodeList cannot be null. Please provide a valid NodeList containing XML elements to iterate over.");
        }
        this.list = list;
        this.currentIndex = 0;
        nextElement();
    }

    /**
     * Returns the next {@link Element} in the iteration.
     *
     * @return the next Element
     * @throws NoSuchElementException if there are no more elements to return
     */
    public Element next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }

        Element e = this.next;
        nextElement();
        return e;
    }

    /**
     * Advances the iterator to the next {@link Element} in the {@link NodeList}.
     * Sets the next Element to null if no more elements are available.
     */
    private void nextElement() {
        Node node;

        while (this.currentIndex < this.list.getLength()) {
            node = this.list.item(this.currentIndex);
            this.currentIndex++;

            if (node.getNodeType() == Node.ELEMENT_NODE) {
                this.next = (Element) node;
                return;
            }
        }

        this.next = null;
    }

    /**
     * Returns {@code true} if the iterator has more elements, otherwise {@code false}.
     *
     * @return {@code true} if the iterator has more elements; {@code false} otherwise
     */
    public boolean hasNext() {
        return this.next != null;
    }

    /**
     * This operation is not supported and will always throw {@link UnsupportedOperationException}.
     *
     * @throws UnsupportedOperationException whenever called
     */
    public void remove() {
        throw new UnsupportedOperationException();
    }
}
