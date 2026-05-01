package edu.epam.rd.autotasks.workload_service.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "workloads")
public class Workload {

    @Id
    private String id;


    @Indexed(unique = true)
    private String username;

    @Indexed
    private String firstName;

    @Indexed
    private String lastName;
    private boolean isActive;

    private List<YearSummary> years;


    @Data
    public static class YearSummary {
        private int year;
        private List<MonthSummary> months;
    }

    @Data
    public static class MonthSummary {
        private int month;
        private long trainingDurationMinutes;
    }
}
