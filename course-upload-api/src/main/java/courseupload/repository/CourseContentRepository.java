package courseupload.repository;

import courseupload.model.CourseContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for CourseContent database operations.
 * This follows the Repository pattern - database access logic is
 * completely separated from business logic. The service layer never
 * writes raw queries, it only calls methods on this interface.
 * By extending JpaRepository, Spring Data JPA automatically provides
 * implementations for common operations at runtime:
 *   - save()       : insert or update a record
 *   - findById()   : find a record by primary key
 *   - findAll()    : retrieve all records
 *   - deleteById() : delete a record by primary key
 * No implementation class is needed - Spring generates it automatically.
 * The two type parameters are:
 *   - CourseContent : the entity this repository manages
 *   - Long          : the type of the primary key
 */
@Repository
public interface CourseContentRepository extends JpaRepository<CourseContent, Long> {
    // No custom queries needed for this project.
    // JpaRepository provides all required operations out of the box.
}
