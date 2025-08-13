package com.studhelp.StudToSELL.entity.enums;

public enum Role {
    VISITOR("Visiteur"),
    SIGNED_USER("Utilisateur inscrit"),
    CITE_OWNER("Gérant de cité universitaire"),
    ADMIN("super utilisateur");
    private final String description;

    Role(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
