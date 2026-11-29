package domain;

import java.io.Serializable;


public abstract class Person implements Serializable {

    
    private String id;
    private String documentId;
    private String firstName;
    private String lastName;
    private String email;
    private boolean active;

  
    public Person(String id, String documentId, String firstName, String lastName, String email) {
        if (isEmpty(id) || isEmpty(documentId) || isEmpty(firstName) || isEmpty(lastName)) {
            throw new IllegalArgumentException("Id, document, first name and last name are required.");
        }
        this.id = id;
        this.documentId = documentId;
        this.firstName = firstName;
        this.lastName = lastName;
        setEmail(email);
        this.active = true;
    }

    protected static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    public String getId() {
        return id;
    }

    public String getDocumentId() {
        return documentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("The e-mail is not valid.");
        }
        this.email = email;
    }

    public boolean isActive() {
        return active;
    }

   
    public void deactivate() {
        active = false;
    }


    public void activate() {
        active = true;
    }

    public String getRole() {
        return "Person";
    }

    public String describe() {
        return "[" + getRole() + "] " + id + " | Doc: " + documentId + " | " + getFullName() + 
                 " | " + email + " | " + (active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    public String toString() {
        return describe();
    }
}
