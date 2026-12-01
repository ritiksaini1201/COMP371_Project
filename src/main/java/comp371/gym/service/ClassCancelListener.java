package comp371.gym.service;

import comp371.gym.domain.FitnessClass;

// Observer pattern, this is the observer interface
// and is added to ClassService with addCancelListener
public interface ClassCancelListener {

    // called after the class is saved with the status CANCELLED
    void onClassCancelled(FitnessClass fitnessClass);
}
