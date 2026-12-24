/** Булева операция над областями. Новая операция = новый класс, существующий код менять не нужно. */
public interface BooleanOperation {
    Region apply(Region a, Region b);

    String getTitle();
}
