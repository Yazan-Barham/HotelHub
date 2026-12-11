package hotelhub.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class RoomLoader {
    private final Map<String, RoomFactory> factories;

    public RoomLoader(Map<String, RoomFactory> factories) {
        this.factories = Map.copyOf(factories);
    }

    public void load(Path file, RoomRepository rooms) throws IOException {
        int lineNumber = 0;
        for (String line : Files.readAllLines(file)) {
            lineNumber++;
            String row = line.strip();
            if (row.isEmpty() || row.startsWith("#")) {
                continue;
            }
            String[] parts = row.split(";", -1);
            String invalidLine = "Invalid room configuration at line " + lineNumber;
            if (parts.length < 2 || parts.length > 3) {
                throw new DomainException(invalidLine);
            }

            String type = parts[0].strip();
            RoomFactory factory = factories.get(type);
            if (factory == null) {
                throw new DomainException(invalidLine);
            }

            try {
                String status = Room.AVAILABLE;
                if (parts.length == 3) {
                    status = parts[2].strip();
                }
                int roomNumber = Integer.parseInt(parts[1].strip());
                Room room = factory.create(roomNumber, status);
                rooms.add(room);
            } catch (IllegalArgumentException | DomainException error) {
                throw new DomainException(invalidLine);
            }
        }
    }
}
