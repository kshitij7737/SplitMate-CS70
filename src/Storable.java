/**
 * Interface for anything that can be saved as one line in the save file.
 * Member and Transaction both implement it.
 *
 * @author Kshitij Taluja
 */
public interface Storable {

    // Separator used between fields in the save file.
    String SEPARATOR = "|";

    // Returns this object as one line for the save file.
    String toFileLine();
}
