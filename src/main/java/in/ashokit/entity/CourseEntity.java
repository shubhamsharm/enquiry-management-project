package in.ashokit.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name="AIT_COURSES")
public class CourseEntity {
	
	
	@Id
	@GeneratedValue
	private Integer CourseId;
	private String CourseName;

}
