package comp371.gym.repository.memory;

import comp371.gym.domain.FitnessClass;
import comp371.gym.repository.FitnessClassRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// in-memory version of FitnessClassRepository
// it is used by the tests and by the --memory option, so no database is needed
// a LinkedHashMap is used so findAll returns the objects in the order they were saved
public class InMemoryFitnessClassRepository implements FitnessClassRepository {

    private final Map<String, FitnessClass> classes = new LinkedHashMap<>();

    // map.put replaces the old object when the id already exists
    // this matches the replaceOne with upsert in the MongoDB version
    @Override
    public void save(FitnessClass fitnessClass) {
        classes.put(fitnessClass.getClassId(), fitnessClass);
    }

    @Override
    public Optional<FitnessClass> findById(String id) {
        return Optional.ofNullable(classes.get(id));
    }

    // a copy of the values is returned so nothing outside can change the real map
    @Override
    public List<FitnessClass> findAll() {
        return new ArrayList<>(classes.values());
    }
}
