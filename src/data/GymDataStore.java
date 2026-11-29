package data;

import domain.Gym;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;


public class GymDataStore {

    private final String filePath = "gym.dat";

    public String getFilePath() {
        return filePath;
    }

    public boolean exists() {
        return new File(filePath).exists();
    }

    public void save(Gym gym) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath))) {
            out.writeObject(gym);
        }
    }

    public Gym load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath))) {
            return (Gym) in.readObject();
        }
    }
}