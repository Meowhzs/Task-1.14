/** Общая база операций: хранит название и использует его в toString(). */
public abstract class AbstractBooleanOperation implements BooleanOperation {
    private final String title;

    protected AbstractBooleanOperation(String title) { this.title = title; }

    @Override public String getTitle() { return title; }

    @Override public String toString() { return title; }
}
