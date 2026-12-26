package com.blood.repository;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileRepository<T extends Serializable> {
    private final Path file;
    public FileRepository(String path) { file = Paths.get(path); }

    @SuppressWarnings("unchecked")
    public List<T> load() {
        if (!Files.exists(file)) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return (List<T>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
    }
    public void save(List<T> items) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path tmp = Paths.get(file + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(tmp))) {
                out.writeObject(new ArrayList<>(items));
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save " + file, e);
        }
    }
}
