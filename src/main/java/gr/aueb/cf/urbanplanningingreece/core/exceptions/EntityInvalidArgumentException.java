package gr.aueb.cf.urbanplanningingreece.core.exceptions;

public class EntityInvalidArgumentException extends RuntimeException {
    private final String entityName;

    public EntityInvalidArgumentException(String entityName, String message) {
        super(message);
        this.entityName = entityName;
    }

    public String getEntityName() {
        return entityName;
    }
}


