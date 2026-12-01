package comp371.gym.repository.mongo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

// opens the connection to MongoDB
// the connection string is read from the MONGODB_URI environment variable
// so the password is never written in the code and never committed to Git
public class MongoConnection implements AutoCloseable {

    // the database name is used when MONGODB_DATABASE is not set
    public static final String DEFAULT_DATABASE = "gym_booking";

    private final MongoClient client;
    private final MongoDatabase database;

    public MongoConnection(String connectionString, String databaseName) {
        client = MongoClients.create(connectionString);
        database = client.getDatabase(databaseName);
    }

    // reads MONGODB_URI and MONGODB_DATABASE from the environment
    // returns null when MONGODB_URI is not set, so Main can print a clear message and stop
    public static MongoConnection fromEnvironment() {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isBlank()) {
            return null;
        }
        String databaseName = System.getenv("MONGODB_DATABASE");
        if (databaseName == null || databaseName.isBlank()) {
            databaseName = DEFAULT_DATABASE;
        }
        return new MongoConnection(uri, databaseName);
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    // deletes everything in this database so the sample data can be loaded again
    // it is used by the --reset option and by the MongoDB test
    public void dropDatabase() {
        database.drop();
    }

    @Override
    public void close() {
        client.close();
    }
}
