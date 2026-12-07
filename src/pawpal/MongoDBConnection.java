package pawpal;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoDBConnection { //klasa za uspostavljanje i upravljanje konekcije na lokalnu bazu

    private static final String URI = "mongodb://localhost:27017"; //adresa lokalnog mongodb servisa na zadanom portu
    private static final String DB_NAME = "pawpalDB";

    private static MongoClient client = null;

    public static MongoDatabase getDatabase() {
        if (client == null) { // provjerava postoji li već kreirana konekcija
            try { // ako ne postoji kreira se klijent i ispisuje potvrda povezivanja
                client = MongoClients.create(URI);
                MongoDatabase db = client.getDatabase(DB_NAME);
                db.runCommand(new Document("ping", 1));
                System.out.println("Uspjesno povezivanje na MongoDB");
            } catch (Exception e) { // obavjestava u slucaju neke greske
                System.out.println("Greska tokom povezivanja na MongoDB");
                e.printStackTrace();
            }
        }
        return client.getDatabase(DB_NAME);
    }

    public static void disconnect() { // diskonektovanje od baze
        if (client != null) {
            client.close();
            client = null;
            System.out.println("MongoDB konekcija zatvorena.");
        }
    }
}