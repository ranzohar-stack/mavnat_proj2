import java.util.ArrayList;
import java.util.List; //TODO: ask if its allowed to use lists

/**
 * Heap
 *
 * An implementation of Fibonacci heap over positive integers 
 * with the possibility of not performing lazy melds and 
 * the possibility of not performing lazy decrease keys.
 *
 */
public class Heap
{
    public final boolean lazyMelds;
    public final boolean lazyDecreaseKeys;
    public HeapItem min;
    // TODO: make sure they are maintained properly
    public int size;
    public int numTrees;
    public int numMarkedNodes;
    public int totalLinks;
    public int totalCuts;
    public int totalHeapifyCosts;
    

    /**
     *
     * Constructor to initialize an empty heap.
     *
     */
    public Heap(boolean lazyMelds, boolean lazyDecreaseKeys)
    {
        this.lazyMelds = lazyMelds;
        this.lazyDecreaseKeys = lazyDecreaseKeys;
        // student code can be added here
    }

    //another constructor that initializes a heap with a single node
    public Heap(int key, String info, boolean lazyMelds, boolean lazyDecreaseKeys) // TODO: change
    {
        this.lazyMelds = lazyMelds;
        this.lazyDecreaseKeys = lazyDecreaseKeys;
        HeapNode new_node = new HeapNode(key, info);
        this.min = new_node.item;
        this.size = 1;
        this.numTrees = 1;
        this.numMarkedNodes = 0;
        this.totalLinks = 0;
        this.totalCuts = 0;
        this.totalHeapifyCosts = 0;
    }


    /**
     * 
     * pre: key > 0
     *
     * Insert (key,info) into the heap and return the newly generated HeapNode.
     *
     */
    public HeapItem insert(int key, String info) 
    {    
        if (this.min == null) // if our Heap is empty
        {
            HeapNode new_node = new HeapNode(key, info);
            this.min = new_node.item;
            this.size = 1;
            return this.min;      
        }
        else { // if our Heap is not empty, create a new Heap with the new node and meld it with this
            Heap new_Heap = new Heap(key, info, this.lazyMelds, this.lazyDecreaseKeys);
            HeapItem inserted_node = new_Heap.min;
            this.meld(new_Heap);
            return inserted_node;
        }        
    }

    /**
     * 
     * Return the minimal HeapNode, null if empty.
     *
     */
    public HeapItem findMin()
    {
        return this.min; 
    }

    /**
     * 
     * Delete the minimal item.
     *
     */
    public void deleteMin()
    {
    if (this.min == null) { return; }

    HeapNode oldMin = this.min;

    // 1. Add all children of min to root list
    HeapNode child = oldMin.child;
    if (child != null)
    {
        HeapNode current = child;
        do 
        {
            HeapNode next = current.next; // save before modification
            current.parent = null;
            if (current.marked)
            {
                current.marked = false;
                this.numMarkedNodes--;
            }
            addNodeToRootList(current);
            current = next;
        } while (current != child);
    }

    // 2. Remove oldMin from root list
    if (oldMin.next == oldMin)
    {
        // oldMin was the only root
        this.min = null;
    }
    else
    {
        oldMin.prev.next = oldMin.next;
        oldMin.next.prev = oldMin.prev;
        this.min = oldMin.next; // temporary, will be fixed by successiveLinking
    }

    this.size--;
    this.numTrees--;

    // 3. Consolidate (also finds new min)
    if (this.min != null)
    {
        successiveLinking();
    }
}

    

    /**
     * 
     * pre: 0<=diff<=x.key
     * 
     * Decrease the key of x by diff and fix the heap.
     * 
     */
    public void decreaseKey(HeapItem x, int diff) 
    {    
        //change x's key
        x.key = x.key - diff;

        // check if heap property is maintained
        if (x.parent == null || x.key >= x.parent.key)
        {
            if (x.key < this.min.key) {this.min = x;}
            return;
        }

        //if we "broke" the heap - we continue here
        if (this.lazyDecreaseKeys)
        {
            //cut x from its parent
            HeapNode y = x.parent;
            cut(x, y);
            //cascading cut on y
            cascadingCut(y);
            //update min if needed
            if (x.key < this.min.key) {this.min = x;}

        }
        else {heapifyUp(x);}
       
    }

    /**
     * 
     * Delete the x from the heap.
     *
     */
    public void delete(HeapItem x) 
    {    
        decreaseKey(x, x.key); // decrease x's key to 0
        deleteMin(); // delete the minimum, which is x
    }


    /**
     * 
     * Meld the heap with heap2
     * pre: heap2.lazyMelds = this.lazyMelds AND heap2.lazyDecreaseKeys = this.lazyDecreaseKeys
     *
     */
    public void meld(Heap heap2)
    {
        if (heap2.min == null) { return; } // if heap2 is empty, nothing to do
        if (this.min == null) // if this heap is empty, just take heap2
        {
            this.min = heap2.min;
            this.size = heap2.size;
            this.numTrees = heap2.numTrees;
            this.numMarkedNodes = heap2.numMarkedNodes;
            this.totalLinks = heap2.totalLinks;
            this.totalCuts = heap2.totalCuts;
            this.totalHeapifyCosts = heap2.totalHeapifyCosts;
            return;
        }

        // concatenate the two root lists
        HeapNode heap1_min_prev = this.min.prev;
        HeapNode heap2_min_prev = heap2.min.prev;
        this.min.prev = heap2_min_prev;
        heap2.min.prev = heap1_min_prev;
        heap1_min_prev.next = heap2.min;
        heap2_min_prev.next = this.min;


        // update min if needed
        if (heap2.min.key < this.min.key) { this.min = heap2.min; }

        // update fields
        this.size += heap2.size;
        this.numTrees += heap2.numTrees;
        this.numMarkedNodes += heap2.numMarkedNodes;
        this.totalLinks += heap2.totalLinks;
        this.totalCuts += heap2.totalCuts;
        this.totalHeapifyCosts += heap2.totalHeapifyCosts;

        if (this.lazyMelds == false)
        {
            successiveLinking();
        }

    }
    
    
    /**
     * 
     * Return the number of elements in the heap
     *   
     */
    public int size()
    {
        return this.size; 
    }


    /**
     * 
     * Return the number of trees in the heap.
     * 
     */
    public int numTrees()
    {
        return this.numTrees; 
    }
    
    
    /**
     * 
     * Return the number of marked nodes in the heap.
     * 
     */
    public int numMarkedNodes()
    {
        return this.numMarkedNodes; 
    }
    
    
    /**
     * 
     * Return the total number of links.
     * 
     */
    public int totalLinks()
    {
        return this.totalLinks; 
    }
    
    
    /**
     * 
     * Return the total number of cuts.
     * 
     */
    public int totalCuts()
    {
        return this.totalCuts; 
    }
    

    /**
     * 
     * Return the total heapify costs.
     * 
     */
    public int totalHeapifyCosts()
    {
        return this.totalHeapifyCosts; 
    }



/**
 * Performs heapify-up operation starting from node x.
 * Swaps keys and info with parent until heap property is satisfied.
 * Used when lazyDecreaseKeys == false.
 * 
 * @param x the node to heapify up
 */
public void heapifyUp(HeapNode x) 
{
    int cost = 0;
    
    while (x.parent != null && x.key < x.parent.key) 
    {
        // Swap key and info between x and parent
        int tempKey = x.key;
        String tempInfo = x.info;
        
        x.key = x.parent.key;
        x.info = x.parent.info;
        
        x.parent.key = tempKey;
        x.parent.info = tempInfo;
        
        cost++;
        x = x.parent;
    }
    
    this.totalHeapifyCosts += cost;
    
    // Update min if needed
    if (x.key < this.min.key) 
    {
        this.min = x;
    }
} 
    
/**
 * Performs a cascading cut operation.
 * Called on the parent of a node that has just been cut.
 * If the parent is unmarked, marks it. If already marked, cuts it and continues upward.
 * 
 * @param y The node to check (parent of the node that was just cut)
 */
public void cascadingCut(HeapNode y) 
{
    HeapNode z = y.parent;
    
    // If y is a root, nothing to do (roots cannot be marked)
    if (z != null) 
    {
        if (!y.marked) 
        {
            // If y is not marked - mark it and we're done
            y.marked = true;
            this.numMarkedNodes++;
        } 
        else 
        {
            // If y is already marked - cut it and continue upward (recursion)
            cut(y, z);
            cascadingCut(z);
        }
    }
}

/**
 * Cuts the link between node x and its parent y, making x a root.
 * 
 * @param x The node to cut
 * @param y The parent of x
 */
public void cut(HeapNode x, HeapNode y) 
{
    // 1. Detach x from y's children list
    x.parent = null;
    
    // If x was marked, unmark it (roots cannot be marked)
    if (x.marked) 
    {
        this.numMarkedNodes--;
        x.marked = false;
    }
    
    y.rank--;
    
    // Fix pointers in y's children list
    if (x.next == x) 
    {
        // x was the only child
        y.child = null;
    } 
    else 
    {
        // There are other siblings
        if (y.child == x) 
        {
            // If y pointed specifically to x, move it to next sibling
            y.child = x.next;
        }
        // Remove x from siblings' circular list
        x.prev.next = x.next;
        x.next.prev = x.prev;
    }
    
    // 2. Add x to the root list
    addNodeToRootList(x);
    
    // 3. Update statistics
    this.totalCuts++;
    
}

/**
 * Adds a detached node to the circular root list.
 * 
 * @param node The node to add to root list
 */
public void addNodeToRootList(HeapNode node) 
{
    // Make node a single-element list to avoid stale pointers
    node.next = node;
    node.prev = node;
    
    if (this.min == null)  { this.min = node;} 
    else 
    {
        // Concatenate to circular list (to the left of min)
        node.next = this.min;
        node.prev = this.min.prev;
        this.min.prev.next = node;
        this.min.prev = node;
    }
    this.numTrees++; // Update number of trees
    if (node.key < this.min.key) // Update min if needed (relevant for deleteMin)
    {
        this.min = node;
    }
}


/**
 * Performs successive linking on the root list.
 * Consolidates trees until all roots have different ranks.
 * Uses a buckets array indexed by rank.
 */
public void successiveLinking() 
{
    if (this.min == null) 
    {
        return;
    }
    
    // Maximum possible rank is log base phi of n, approximately 1.44 * log2(n)
    // Using 45 to be safe (enough for n up to 2^31)
    int maxRank = 45; //TODO: change if needed
    HeapNode[] buckets = new HeapNode[maxRank];
    
    // Collect all roots into a list (need to do this first because we modify the structure)
    HeapNode current = this.min;
    List<HeapNode> roots = new ArrayList<>();
    do 
    {
        roots.add(current);
        current = current.next;
    } while (current != this.min);
    
    // Process each root
    for (HeapNode node : roots) 
    {
        // Detach node from list
        node.next = node;
        node.prev = node;
        node.parent = null;
        
        int rank = node.rank;
        
        // While there's a collision at this rank, link the trees
        while (buckets[rank] != null) 
        {
            HeapNode other = buckets[rank];
            buckets[rank] = null;
            
            // Link: smaller key becomes parent
            node = link(node, other);
            rank++;
        }
        
        buckets[rank] = node;
    }
    
    // Rebuild root list from buckets
    this.min = null;
    this.numTrees = 0;
    
    for (HeapNode node : buckets) 
    {
        if (node != null) 
        {
            node.next = node;
            node.prev = node;
            
            if (this.min == null) 
            {
                this.min = node;
            } 
            else 
            {
                // Add to root list
                node.next = this.min;
                node.prev = this.min.prev;
                this.min.prev.next = node;
                this.min.prev = node;
                
                // Update min if needed
                if (node.key < this.min.key) 
                {
                    this.min = node;
                }
            }
            
            this.numTrees++;
        }
    }
}

/**
 * Links two trees of the same rank.
 * The tree with smaller key becomes the parent.
 * 
 * @param x First tree root
 * @param y Second tree root
 * @return The root of the combined tree
 */
public HeapNode link(HeapNode x, HeapNode y) 
{
    // Make sure x has the smaller key (x will be parent)
    if (y.key < x.key) 
    {
        HeapNode temp = x;
        x = y;
        y = temp;
    }
    
    // Make y a child of x
    y.parent = x;
    
    if (x.child == null) 
    {
        // x has no children yet
        x.child = y;
        y.next = y;
        y.prev = y;
    } 
    else 
    {
        // Add y to x's children list
        y.next = x.child;
        y.prev = x.child.prev;
        x.child.prev.next = y;
        x.child.prev = y;
    }
    
    x.rank++;
    this.totalLinks++;
    
    return x;
}







    /**
     * Class implementing a node in a ExtendedFibonacci Heap.
     *  
     */
    public static class HeapNode{
        public HeapItem item;
        public HeapNode child;
        public HeapNode next;
        public HeapNode prev;
        public HeapNode parent;
        public int rank;
        public boolean marked; // added, relevant when lazyDecreaseKeys = true

        /**
         * Constructor
         */
        public HeapNode(int key, String info)
        {
            this.item = new HeapItem(this,key, info);
            this.child = null;
            this.next = this;
            this.prev = this;
            this.parent = null;
            this.rank = 0; // TODO: verify correctness
            this.marked = false; // added, relevant when lazyDecreaseKeys = true
    }
    }

    /**
     * Class implementing an item in a Heap.
     *  
     */
    public static class HeapItem {
            public HeapNode node;
            public int key;
            public String info;


        /**
         * Constructor
         */
        public HeapItem(HeapNode node, int key, String info)
        {
            this.node = node;
            this.key = key;
            this.info = info;
        }
    }

}