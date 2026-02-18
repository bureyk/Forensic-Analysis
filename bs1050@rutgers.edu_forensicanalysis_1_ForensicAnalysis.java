package forensic;

/**
 * This class represents a forensic analysis system that manages DNA data using
 * BSTs.
 * Contains methods to create, read, update, delete, and flag profiles.
 * 
 * @author Kal Pandit
 */
public class ForensicAnalysis {

    private TreeNode treeRoot;            // BST's root
    private String firstUnknownSequence;
    private String secondUnknownSequence;

    public ForensicAnalysis () {
        treeRoot = null;
        firstUnknownSequence = null;
        secondUnknownSequence = null;
    }

    /**
     * Builds a simplified forensic analysis database as a BST and populates unknown sequences.
     * The input file is formatted as follows:
     * 1. one line containing the number of people in the database, say p
     * 2. one line containing first unknown sequence
     * 3. one line containing second unknown sequence
     * 2. for each person (p), this method:
     * - reads the person's name
     * - calls buildSingleProfile to return a single profile.
     * - calls insertPerson on the profile built to insert into BST.
     *      Use the BST insertion algorithm from class to insert.
     * 
     * DO NOT EDIT this method, IMPLEMENT buildSingleProfile and insertPerson.
     * 
     * @param filename the name of the file to read from
     */
    public void buildTree(String filename) {
        // DO NOT EDIT THIS CODE
        StdIn.setFile(filename); // DO NOT remove this line

        // Reads unknown sequences
        String sequence1 = StdIn.readLine();
        firstUnknownSequence = sequence1;
        String sequence2 = StdIn.readLine();
        secondUnknownSequence = sequence2;
        
        int numberOfPeople = Integer.parseInt(StdIn.readLine()); 

        for (int i = 0; i < numberOfPeople; i++) {
            // Reads name, count of STRs
            String fname = StdIn.readString();
            String lname = StdIn.readString();
            String fullName = lname + ", " + fname;
            // Calls buildSingleProfile to create
            Profile profileToAdd = createSingleProfile();
            // Calls insertPerson on that profile: inserts a key-value pair (name, profile)
            insertPerson(fullName, profileToAdd);
        }
    }

    /** 
     * Reads ONE profile from input file and returns a new Profile.
     * Do not add a StdIn.setFile statement, that is done for you in buildTree.
    */
    public Profile createSingleProfile() {
        // Reading in the number of STRs associated
        int numSTRs = StdIn.readInt();
        // Creating array of STR objects
        STR[] strs = new STR[numSTRs];
        // inserting objects into array
        for (int i = 0; i < numSTRs; i++) {
            // Reading STR name and the occurrences
            String strName = StdIn.readString();
            int occurrences = StdIn.readInt();
            // Creating a object and adding into array
            strs[i] = new STR(strName, occurrences);
        }
        // returning new Profile object using the data
        return new Profile(strs);
    }

    /**
     * Inserts a node with a new (key, value) pair into
     * the binary search tree rooted at treeRoot.
     * 
     * Names are the keys, Profiles are the values.
     * USE the compareTo method on keys.
     * 
     * @param newProfile the profile to be inserted
     */
    public void insertPerson(String name, Profile newProfile) {
        //new TreeNode with provided name and profile
        TreeNode newNode = new TreeNode(name, newProfile, null, null);
        // If the tree is empty
        if (treeRoot == null) {
            // set the new node as the root
            treeRoot = newNode;
        } else {
            //find the correct position
            TreeNode current = treeRoot;
            TreeNode parent;
            while (true) {
                parent = current;
                //determine the direction to move in the tree
                if (name.compareTo(current.getName()) < 0) {
                    current = current.getLeft();
                    // If the left child is null
                    if (current == null) {
                        //insert the new node here
                        parent.setLeft(newNode);
                        return;
                    }
                } else {
                    current = current.getRight();
                    //if the right child is null
                    if (current == null) {
                        //insert the new node here
                        parent.setRight(newNode);
                        return;
                    }
                }
            }
        }
    }

    /**
     * Finds the number of profiles in the BST whose interest status matches
     * isOfInterest.
     *
     * @param isOfInterest the search mode: whether we are searching for unmarked or
     *                     marked profiles. true if yes, false otherwise
     * @return the number of profiles according to the search mode marked
     */
    public int getMatchingProfileCount(boolean isOfInterest) {
        return getMatchingProfileCountHelper(treeRoot, isOfInterest);
    }

    /**
     * Helper method to recursively find the matching profile count
     * */
    private int getMatchingProfileCountHelper(TreeNode root, boolean isOfInterest) {
        if (root == null) {
            return 0;
        }

        int count = 0;
        if (root.getProfile().getMarkedStatus() == isOfInterest) {
            count = 1;
        }

        count += getMatchingProfileCountHelper(root.getLeft(), isOfInterest);
        count += getMatchingProfileCountHelper(root.getRight(), isOfInterest);

        return count;
    }

    /**
     * Helper method that counts the # of STR occurrences in a sequence.
     * Provided method - DO NOT UPDATE.
     * 
     * @param sequence the sequence to search
     * @param STR      the STR to count occurrences of
     * @return the number of times STR appears in sequence
     */
    private int numberOfOccurrences(String sequence, String STR) {
        
        // DO NOT EDIT THIS CODE
        
        int repeats = 0;
        // STRs can't be greater than a sequence
        if (STR.length() > sequence.length())
            return 0;
        
            // indexOf returns the first index of STR in sequence, -1 if not found
        int lastOccurrence = sequence.indexOf(STR);
        
        while (lastOccurrence != -1) {
            repeats++;
            // Move start index beyond the last found occurrence
            lastOccurrence = sequence.indexOf(STR, lastOccurrence + STR.length());
        }
        return repeats;
    }

    /**
     * Traverses the BST at treeRoot to mark profiles if:
     * - For each STR in profile STRs: at least half of STR occurrences match (round
     * UP)
     * - If occurrences THROUGHOUT DNA (first + second sequence combined) matches
     * occurrences, add a match
     */
    public void flagProfilesOfInterest() {
        //level-order traversal of the BST to mark profiles of interest
        Queue<TreeNode> queue = new Queue<>();

        // enqueue the node for further processing on it
        if (treeRoot != null) {
            queue.enqueue(treeRoot);
        }

        // process until queue is empty
        while (!queue.isEmpty()) {
            // get the current node at the front of queue
            TreeNode current = queue.dequeue();
            // get the profile associated with node
            Profile profile = current.getProfile();
            // fetch the STRs of the profile
            STR[] strs = profile.getStrs();

            int matchingStrCount = 0;  // Count matching STRs for each profile

            // traverse over the STRs of the profile
            for (STR str : strs) {
                int occurrencesInProfile = str.getOccurrences();
                int totalOccurrences = numberOfOccurrences(firstUnknownSequence + secondUnknownSequence, str.getStrString());
                int halfOccurrences = (int) Math.ceil(occurrencesInProfile / 2.0);

                // Check if occurrences match in BOTH profile and combined sequences
                if (occurrencesInProfile == totalOccurrences && occurrencesInProfile >= halfOccurrences) {
                    matchingStrCount++;
                }
            }

            // Mark profile if at least half of its STRs have matching occurrences
            profile.setInterestStatus(matchingStrCount >= (strs.length + 1) / 2);

            // Pushing child nodes to queue if they are not null
            if (current.getLeft() != null) {
                queue.enqueue(current.getLeft());
            }
            if (current.getRight() != null) {
                queue.enqueue(current.getRight());
            }
        }
    }

    /**
     * Uses a level-order traversal to populate an array of unmarked Strings representing unmarked people's names.
     * - USE the getMatchingProfileCount method to get the resulting array length.
     * - USE the provided Queue class to investigate a node and enqueue its
     * neighbors.
     * 
     * @return the array of unmarked people
     */
    public String[] getUnmarkedPeople() {

        // Count the number of unmarked profiles
        int unmarkedCount = getMatchingProfileCount(false);
        String[] unmarkedPeople = new String[unmarkedCount];
        // queue to traverse the BST
        Queue<TreeNode> queue = new Queue<>();

        // equeue the nodes for further processing
        if (treeRoot != null) {
            queue.enqueue(treeRoot);
        }

        int index = 0;

        // process until queue is empty
        while (!queue.isEmpty()) {
            // get the node at head of queue
            TreeNode current = queue.dequeue();
            // get associated profile
            Profile profile = current.getProfile();

            // if status is not Marked
            if (!profile.getMarkedStatus()) {
                // add the profile name to the list(array)
                unmarkedPeople[index++] = current.getName();
            }

            // Pushing child nodes to queue if they are not null
            if (current.getLeft() != null) {
                queue.enqueue(current.getLeft());
            }
            if (current.getRight() != null) {
                queue.enqueue(current.getRight());
            }
        }

        return unmarkedPeople;
    }

    /**
     * Removes a SINGLE node from the BST rooted at treeRoot, given a full name (Last, First)
     * This is similar to the BST delete we have seen in class.
     * 
     * If a profile containing fullName doesn't exist, do nothing.
     * You may assume that all names are distinct.
     * 
     * @param fullName the full name of the person to delete
     */
    public void removePerson(String fullName) {
        treeRoot = removePersonHelper(treeRoot, fullName);
    }


    /**
     * Helper function to recursively perform node removal
     */
    private TreeNode removePersonHelper(TreeNode root, String fullName) {
        if (root == null) {
            return null;
        }

        // comparing name
        int compareResult = fullName.compareTo(root.getName());
        // start traversing left node
        if (compareResult < 0) {
            root.setLeft(removePersonHelper(root.getLeft(), fullName));
        } else if (compareResult > 0) {
            // traverse right node
            root.setRight(removePersonHelper(root.getRight(), fullName));
        } else {
            // Case 1: No child or one child
            if (root.getLeft() == null) {
                return root.getRight();
            } else if (root.getRight() == null) {
                return root.getLeft();
            }

            // Case 2: Two children
            TreeNode successor = findSuccessor(root.getRight());
            root.setName(successor.getName());
            root.setProfile(successor.getProfile());
            root.setRight(removePersonHelper(root.getRight(), successor.getName()));
        }
        return root;
    }

    /**
     * Helper function for node removal to get successors of the node
     */
    private TreeNode findSuccessor(TreeNode node) {
        TreeNode current = node;
        while (current.getLeft() != null) {
            current = current.getLeft();
        }
        return current;
    }


    /**
     * Clean up the tree by using previously written methods to remove unmarked
     * profiles.
     * Requires the use of getUnmarkedPeople and removePerson.
     */
    public void cleanupTree() {
        String[] unmarkedPeople = getUnmarkedPeople();
        // traversing the list of unmarked profiles
        for (String fullName : unmarkedPeople) {
            // removing the nodes of associated names
            removePerson(fullName);
        }
    }

    /**
     * Gets the root of the binary search tree.
     *
     * @return The root of the binary search tree.
     */
    public TreeNode getTreeRoot() {
        return treeRoot;
    }

    /**
     * Sets the root of the binary search tree.
     *
     * @param newRoot The new root of the binary search tree.
     */
    public void setTreeRoot(TreeNode newRoot) {
        treeRoot = newRoot;
    }

    /**
     * Gets the first unknown sequence.
     * 
     * @return the first unknown sequence.
     */
    public String getFirstUnknownSequence() {
        return firstUnknownSequence;
    }

    /**
     * Sets the first unknown sequence.
     * 
     * @param newFirst the value to set.
     */
    public void setFirstUnknownSequence(String newFirst) {
        firstUnknownSequence = newFirst;
    }

    /**
     * Gets the second unknown sequence.
     * 
     * @return the second unknown sequence.
     */
    public String getSecondUnknownSequence() {
        return secondUnknownSequence;
    }

    /**
     * Sets the second unknown sequence.
     * 
     * @param newSecond the value to set.
     */
    public void setSecondUnknownSequence(String newSecond) {
        secondUnknownSequence = newSecond;
    }

}
