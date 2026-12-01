package comp371.gym.repository;

import comp371.gym.domain.FitnessClass;

import java.util.List;
import java.util.Optional;

// the storage methods that the services need for classes
public interface FitnessClassRepository {

    // saves a new class, or replaces the stored class that has the same id
    void save(FitnessClass fitnessClass);

    // Optional.empty() means that no class has this id
    Optional<FitnessClass> findById(String classId);

    List<FitnessClass> findAll();
}
