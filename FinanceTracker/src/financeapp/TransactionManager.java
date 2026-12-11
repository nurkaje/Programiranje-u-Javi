package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.util.ArrayList;

public class TransactionManager {

    private final MongoCollection<Document> collection;

    public TransactionManager() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        collection = db.getCollection("transactions");
    }

    // Spremanje transakcije u bazu
    public void addTransaction(Transaction t) {
        collection.insertOne(t.toDocument());
    }

    // Citaj sve transakcije iz baze
    public ArrayList<Transaction> getAllTransactions() {
        ArrayList<Transaction> list = new ArrayList<>();

        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            while (cursor.hasNext()) {
                Document d = cursor.next();

                list.add(new Transaction(
                        d.getString("Vrsta"),
                        d.getDouble("Iznos"),
                        d.getString("Opis")
                ));
            }
        }

        return list;
    }

    // Izracunavanje ukupnog prihoda
    public double getTotalIncome() {
        double total = 0;

        for (Transaction t : getAllTransactions()) {
            if (t.getType().equals("Prihod")) {
                total += t.getAmount();
            }
        }

        return total;
    }

    // Izracunavanje ukupnog rashoda
    public double getTotalExpense() {
        double total = 0;

        for (Transaction t : getAllTransactions()) {
            if (t.getType().equals("Rashod")) {
                total += t.getAmount();
            }
        }

        return total;
    }
}
