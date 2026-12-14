package com.safetynet.alerts.repository;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.model.SafetyNetData;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Repository
public class JsonDataRepository implements DataRepository {

    private static final Logger logger =
            LogManager.getLogger(JsonDataRepository.class);

    private final JsonMapper jsonMapper;
    private final Path dataFile;

    private SafetyNetData data;

    public JsonDataRepository(
            JsonMapper jsonMapper,
            @Value("${safetynet.data.file:src/main/resources/data.json}")
            String dataFilePath
    ) {
        this.jsonMapper = jsonMapper;
        this.dataFile = Path.of(dataFilePath);
    }

    @PostConstruct
    public void loadData() {

        try {

            if (Files.notExists(dataFile)) {
                initializeDataFile();
            }

            data = jsonMapper.readValue(
                    dataFile.toFile(),
                    SafetyNetData.class
            );

            logger.info(
                    "SafetyNet data loaded successfully from {}",
                    dataFile.toAbsolutePath()
            );

        } catch (IOException exception) {

            logger.error(
                    "Unable to load SafetyNet data from {}",
                    dataFile.toAbsolutePath(),
                    exception
            );

            throw new IllegalStateException(
                    "Unable to load SafetyNet data",
                    exception
            );
        }
    }

    private void initializeDataFile() throws IOException {

        Path parent = dataFile.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        ClassPathResource resource =
                new ClassPathResource("data.json");

        try (InputStream inputStream =
                     resource.getInputStream()) {

            Files.copy(
                    inputStream,
                    dataFile
            );
        }

        logger.info(
                "Persistent SafetyNet data file initialized at {}",
                dataFile.toAbsolutePath()
        );
    }

    private void saveData() {

        try {

            Path parent = dataFile.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            jsonMapper.writeValue(
                    dataFile.toFile(),
                    data
            );

            logger.debug(
                    "SafetyNet data persisted successfully to {}",
                    dataFile.toAbsolutePath()
            );

        } catch (IOException exception) {

            logger.error(
                    "Unable to persist SafetyNet data to {}",
                    dataFile.toAbsolutePath(),
                    exception
            );

            throw new IllegalStateException(
                    "Unable to persist SafetyNet data",
                    exception
            );
        }
    }

    @Override
    public List<Person> getPersons() {
        return data.getPersons();
    }

    @Override
    public List<FireStation> getFirestations() {
        return data.getFirestations();
    }

    @Override
    public List<MedicalRecord> getMedicalRecords() {
        return data.getMedicalrecords();
    }

    @Override
    public Person addPerson(Person person) {

        data.getPersons().add(person);
        saveData();

        return person;
    }

    @Override
    public Optional<Person> updatePerson(Person updatedPerson) {

        Optional<Person> personToUpdate =
                data.getPersons()
                        .stream()
                        .filter(person ->
                                person.getFirstName()
                                        .equalsIgnoreCase(
                                                updatedPerson.getFirstName()
                                        )
                                        &&
                                        person.getLastName()
                                                .equalsIgnoreCase(
                                                        updatedPerson.getLastName()
                                                )
                        )
                        .findFirst();

        personToUpdate.ifPresent(person -> {

            person.setAddress(updatedPerson.getAddress());
            person.setCity(updatedPerson.getCity());
            person.setZip(updatedPerson.getZip());
            person.setPhone(updatedPerson.getPhone());
            person.setEmail(updatedPerson.getEmail());

            saveData();
        });

        return personToUpdate;
    }

    @Override
    public boolean deletePerson(
            String firstName,
            String lastName
    ) {

        boolean deleted =
                data.getPersons()
                        .removeIf(person ->
                                person.getFirstName()
                                        .equalsIgnoreCase(firstName)
                                        &&
                                        person.getLastName()
                                                .equalsIgnoreCase(lastName)
                        );

        if (deleted) {
            saveData();
        }

        return deleted;
    }

    @Override
    public FireStation addFireStation(FireStation fireStation) {

        data.getFirestations().add(fireStation);
        saveData();

        return fireStation;
    }

    @Override
    public Optional<FireStation> updateFireStation(
            FireStation updatedFireStation
    ) {

        Optional<FireStation> fireStationToUpdate =
                data.getFirestations()
                        .stream()
                        .filter(fireStation ->
                                fireStation.getAddress()
                                        .equalsIgnoreCase(
                                                updatedFireStation.getAddress()
                                        )
                        )
                        .findFirst();

        fireStationToUpdate.ifPresent(fireStation -> {

            fireStation.setStation(
                    updatedFireStation.getStation()
            );

            saveData();
        });

        return fireStationToUpdate;
    }

    @Override
    public boolean deleteFireStationByAddress(String address) {

        boolean deleted =
                data.getFirestations()
                        .removeIf(fireStation ->
                                fireStation.getAddress()
                                        .equalsIgnoreCase(address)
                        );

        if (deleted) {
            saveData();
        }

        return deleted;
    }

    @Override
    public boolean deleteFireStationsByStation(
            String stationNumber
    ) {

        boolean deleted =
                data.getFirestations()
                        .removeIf(fireStation ->
                                fireStation.getStation()
                                        .equals(stationNumber)
                        );

        if (deleted) {
            saveData();
        }

        return deleted;
    }

    @Override
    public MedicalRecord addMedicalRecord(
            MedicalRecord medicalRecord
    ) {

        data.getMedicalrecords().add(medicalRecord);
        saveData();

        return medicalRecord;
    }

    @Override
    public Optional<MedicalRecord> updateMedicalRecord(
            MedicalRecord updatedMedicalRecord
    ) {

        Optional<MedicalRecord> recordToUpdate =
                data.getMedicalrecords()
                        .stream()
                        .filter(record ->
                                record.getFirstName()
                                        .equalsIgnoreCase(
                                                updatedMedicalRecord.getFirstName()
                                        )
                                        &&
                                        record.getLastName()
                                                .equalsIgnoreCase(
                                                        updatedMedicalRecord.getLastName()
                                                )
                        )
                        .findFirst();

        recordToUpdate.ifPresent(record -> {

            record.setBirthdate(
                    updatedMedicalRecord.getBirthdate()
            );

            record.setMedications(
                    updatedMedicalRecord.getMedications()
            );

            record.setAllergies(
                    updatedMedicalRecord.getAllergies()
            );

            saveData();
        });

        return recordToUpdate;
    }

    @Override
    public boolean deleteMedicalRecord(
            String firstName,
            String lastName
    ) {

        boolean deleted =
                data.getMedicalrecords()
                        .removeIf(record ->
                                record.getFirstName()
                                        .equalsIgnoreCase(firstName)
                                        &&
                                        record.getLastName()
                                                .equalsIgnoreCase(lastName)
                        );

        if (deleted) {
            saveData();
        }

        return deleted;
    }
}
