package pawpal;

import org.bson.Document;

public class Dog {
    private String id;
    private String name;
    private int age;
    private String breed;
    private String status;
    private String size;


    public Dog(String name, int age, String breed, String status, String size) { // Konstruktor za novog psa (prije njegovog upisa u bazu)
        this.name = name;
        this.age = age;
        this.breed = breed;
        this.status = status;
        this.size = size;
    }

    public Dog(String id, String name, int age, String breed, String status, String size) { // Konstruktor za psa učitanog iz MongoDB baze
        this.id = id;
        this.name = name;
        this.age = age;
        this.breed = breed;
        this.status = status;
        this.size = size;
    }

    public Document toDocument() { // Pretvaranje Java objekta u MongoDB dokument
        return new Document("ime", name)
                .append("dob", age)
                .append("pasmina", breed)
                .append("status", status)
                .append("velicina", size);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public void printDetails() {
        System.out.println("ID: " + id + ", Ime: " + name + ", Dob: " + age +
                ", Pasmina: " + breed + ", Status: " + status + ", Velicina: " + size);
    }
}