package pawpal;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class DogManager {

    private final MongoCollection<Document> collection;

    public DogManager() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        collection = db.getCollection("psi");
        initInitialDogs();
    }

    // ubaci 4 pocetna psa ako je kolekcija prazna
    private void initInitialDogs() {
        if (collection.countDocuments() == 0) {
            addDog(new Dog("Rex", 3, "Mješanac", "U skloništu", "Srednji"));
            addDog(new Dog("Luna", 2, "Labrador", "U skloništu", "Veliki"));
            addDog(new Dog("Boris", 7, "Mješanac", "U skloništu", "Veliki"));
            addDog(new Dog("Zara", 1, "Husky", "U skloništu", "Srednji"));
        }
    }

    public void addDog(Dog dog) {
        Document doc = dog.toDocument();
        collection.insertOne(doc);
    }

    public ArrayList<Dog> getAllDogs() {
        ArrayList<Dog> psi = new ArrayList<>();
        MongoCursor<Document> cursor = collection.find().iterator();

        while (cursor.hasNext()) {
            Document doc = cursor.next();
            String id = doc.getObjectId("_id").toHexString();
            String name = doc.getString("ime");
            int age = doc.getInteger("dob", 0);
            String breed = doc.getString("pasmina");
            String status = doc.getString("status");
            String size = doc.getString("velicina");

            psi.add(new Dog(id, name, age, breed, status, size));
        }
        return psi;
    }

    public void updateDog(String id, String name, int age, String breed, String status, String size) { //azuriranje pasa
        ObjectId objectId = new ObjectId(id);
        collection.updateOne(
                Filters.eq("_id", objectId),
                Updates.combine(
                        Updates.set("ime", name),
                        Updates.set("dob", age),
                        Updates.set("pasmina", breed),
                        Updates.set("status", status),
                        Updates.set("velicina", size)
                )
        );
    }

    public void deleteDog(String id) { //brisanje psa
        ObjectId objectId = new ObjectId(id);
        collection.deleteOne(Filters.eq("_id", objectId));
    }

    // ne brise zapis, samo mijenja status u Udomljen
    public void adoptDog(String id) {
        ObjectId objectId = new ObjectId(id);
        collection.updateOne(
                Filters.eq("_id", objectId),
                Updates.set("status", "Udomljen")
        );
    }

    public void exportReport(String filePath) throws IOException { //eksportovanje izvjestaja u fajlu
        ArrayList<Dog> psi = getAllDogs();

        int total = psi.size();
        int uSklonistu = 0;
        int udomljeni = 0;
        int naLijecenju = 0;

        int mali = 0;
        int srednji = 0;
        int veliki = 0;

        for (Dog p : psi) {
            if (p.getStatus().equals("U skloništu")) {
                uSklonistu++;
            } else if (p.getStatus().equals("Udomljen")) {
                udomljeni++;
            } else if (p.getStatus().equals("Na liječenju")) {
                naLijecenju++;
            }

            if (p.getSize().equals("Mali")) {
                mali++;
            } else if (p.getSize().equals("Srednji")) {
                srednji++;
            } else if (p.getSize().equals("Veliki")) {
                veliki++;
            }
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("Ukupno pasa: " + total);
            writer.println("U skloništu: " + uSklonistu);
            writer.println("Udomljeni: " + udomljeni);
            writer.println("Na liječenju: " + naLijecenju);
            writer.println();
            writer.println("Po veličini:");
            writer.println("Mali: " + mali);
            writer.println("Srednji: " + srednji);
            writer.println("Veliki: " + veliki);
        }
    }
}