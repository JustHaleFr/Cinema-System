package cinema.io;

import cinema.repository.DataStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// Saves all the data in one binary file and reads it back.
public class DataPersistence {
    private static final String FILE_NAME = "cinema.bin";

    public static boolean fileExists() {
        File f = new File(FILE_NAME);
        return f.exists();
    }

    public static void save(DataStore ds) throws IOException {
        ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME));
        out.writeObject(ds);
        out.close();
    }

    public static DataStore load() throws IOException, ClassNotFoundException {
        ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME));
        DataStore ds = (DataStore) in.readObject();
        in.close();
        return ds;
    }
}
