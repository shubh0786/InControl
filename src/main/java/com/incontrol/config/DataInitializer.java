package com.incontrol.config;

import com.incontrol.model.*;
import com.incontrol.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final SiteRepository siteRepository;
    private final EquipmentRepository equipmentRepository;
    private final ScheduledTaskRepository scheduledTaskRepository;
    private final FormTemplateRepository formTemplateRepository;
    private final FormFieldRepository formFieldRepository;
    private final SupplierRepository supplierRepository;
    private final TrainingModuleRepository trainingModuleRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final TemperatureReadingRepository temperatureReadingRepository;
    private final TaskCompletionRepository taskCompletionRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           OrganizationRepository organizationRepository,
                           SiteRepository siteRepository,
                           EquipmentRepository equipmentRepository,
                           ScheduledTaskRepository scheduledTaskRepository,
                           FormTemplateRepository formTemplateRepository,
                           FormFieldRepository formFieldRepository,
                           SupplierRepository supplierRepository,
                           TrainingModuleRepository trainingModuleRepository,
                           QuizQuestionRepository quizQuestionRepository,
                           TemperatureReadingRepository temperatureReadingRepository,
                           TaskCompletionRepository taskCompletionRepository,
                           BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.siteRepository = siteRepository;
        this.formTemplateRepository = formTemplateRepository;
        this.formFieldRepository = formFieldRepository;
        this.equipmentRepository = equipmentRepository;
        this.scheduledTaskRepository = scheduledTaskRepository;
        this.supplierRepository = supplierRepository;
        this.trainingModuleRepository = trainingModuleRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.temperatureReadingRepository = temperatureReadingRepository;
        this.taskCompletionRepository = taskCompletionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        log.info("Seeding demo data...");

        // Organization
        Organization org = new Organization("Demo Restaurant Group", "Restaurant");
        org.setOnboardingComplete(true);
        org = organizationRepository.save(org);

        // Sites
        Site site1 = new Site("Main Kitchen", org);
        site1.setAddress("123 Food St");
        site1 = siteRepository.save(site1);

        Site site2 = new Site("Downtown Cafe", org);
        site2.setAddress("456 Cafe Ave");
        site2 = siteRepository.save(site2);

        // Users
        User admin = new User("admin@incontrol.com", passwordEncoder.encode("password123"), "Admin", "User", Role.ADMIN);
        admin.setOrganization(org);
        admin.setSite(site1);
        admin.setPin("1234");
        admin = userRepository.save(admin);

        User manager = new User("manager@incontrol.com", passwordEncoder.encode("password123"), "Manager", "Demo", Role.MANAGER);
        manager.setOrganization(org);
        manager.setSite(site1);
        manager.setPin("5678");
        manager = userRepository.save(manager);

        User staff = new User("staff@incontrol.com", passwordEncoder.encode("password123"), "Staff", "Member", Role.STAFF);
        staff.setOrganization(org);
        staff.setSite(site1);
        staff.setPin("9012");
        staff = userRepository.save(staff);

        // Equipment for Site 1
        Equipment walkInFridge = new Equipment("Walk-in Fridge", "Refrigeration", site1);
        walkInFridge.setMinTemp(1.0);
        walkInFridge.setMaxTemp(4.0);
        walkInFridge.setMonitoringEnabled(true);
        walkInFridge.setLocation("Main Kitchen");
        walkInFridge = equipmentRepository.save(walkInFridge);

        Equipment freezer = new Equipment("Freezer", "Freezer", site1);
        freezer.setMinTemp(-22.0);
        freezer.setMaxTemp(-18.0);
        freezer.setMonitoringEnabled(true);
        freezer.setLocation("Main Kitchen");
        freezer = equipmentRepository.save(freezer);

        Equipment displayFridge = new Equipment("Display Fridge", "Refrigeration", site1);
        displayFridge.setMinTemp(2.0);
        displayFridge.setMaxTemp(5.0);
        displayFridge.setMonitoringEnabled(true);
        displayFridge.setLocation("Front Counter");
        displayFridge = equipmentRepository.save(displayFridge);

        // Scheduled Tasks for Site 1
        ScheduledTask task1 = new ScheduledTask();
        task1.setTitle("Check Fridge Temperatures");
        task1.setDescription("Record temperatures for all refrigeration units");
        task1.setSite(site1);
        task1.setFrequency(ScheduledTask.Frequency.DAILY);
        task1.setPriority(ScheduledTask.Priority.HIGH);
        task1.setDueTime(LocalTime.of(8, 0));
        task1.setAssignedTo(staff);
        task1 = scheduledTaskRepository.save(task1);

        ScheduledTask task2 = new ScheduledTask();
        task2.setTitle("Clean Kitchen Surfaces");
        task2.setDescription("Sanitize all prep surfaces and work areas");
        task2.setSite(site1);
        task2.setFrequency(ScheduledTask.Frequency.DAILY);
        task2.setPriority(ScheduledTask.Priority.MEDIUM);
        task2.setDueTime(LocalTime.of(10, 0));
        task2.setAssignedTo(staff);
        task2 = scheduledTaskRepository.save(task2);

        ScheduledTask task3 = new ScheduledTask();
        task3.setTitle("Inspect Delivery Area");
        task3.setDescription("Check delivery area for cleanliness and organization");
        task3.setSite(site1);
        task3.setFrequency(ScheduledTask.Frequency.DAILY);
        task3.setPriority(ScheduledTask.Priority.MEDIUM);
        task3.setDueTime(LocalTime.of(7, 0));
        task3.setAssignedTo(staff);
        task3 = scheduledTaskRepository.save(task3);

        ScheduledTask task4 = new ScheduledTask();
        task4.setTitle("Deep Clean Fryers");
        task4.setDescription("Full fryer cleaning and oil change");
        task4.setSite(site1);
        task4.setFrequency(ScheduledTask.Frequency.WEEKLY);
        task4.setPriority(ScheduledTask.Priority.HIGH);
        task4.setDueTime(LocalTime.of(15, 0));
        task4.setAssignedTo(staff);
        task4 = scheduledTaskRepository.save(task4);

        ScheduledTask task5 = new ScheduledTask();
        task5.setTitle("Monthly Equipment Maintenance");
        task5.setDescription("Inspect and maintain all kitchen equipment");
        task5.setSite(site1);
        task5.setFrequency(ScheduledTask.Frequency.MONTHLY);
        task5.setPriority(ScheduledTask.Priority.HIGH);
        task5.setDueTime(LocalTime.of(9, 0));
        task5.setAssignedTo(manager);
        task5 = scheduledTaskRepository.save(task5);

        // Form Template 1: Daily Opening Checklist
        FormTemplate form1 = new FormTemplate();
        form1.setName("Daily Opening Checklist");
        form1.setDescription("Morning opening checks for the kitchen");
        form1.setSite(site1);
        form1.setCreatedBy(admin);
        form1 = formTemplateRepository.save(form1);

        addFormField(form1, "Kitchen Checks", FormField.FieldType.SECTION_HEADER, 0, false, null, null, null);
        addFormField(form1, "Floors clean", FormField.FieldType.CHECKBOX, 1, true, null, null, null);
        addFormField(form1, "Surfaces sanitized", FormField.FieldType.CHECKBOX, 2, true, null, null, null);
        addFormField(form1, "Walk-in Fridge Temp", FormField.FieldType.TEMPERATURE, 3, true, 1.0, 4.0, null);
        addFormField(form1, "Freezer Temp", FormField.FieldType.TEMPERATURE, 4, true, -22.0, -18.0, null);
        addFormField(form1, "Notes", FormField.FieldType.TEXTAREA, 5, false, null, null, "Additional notes");

        // Form Template 2: Delivery Inspection
        FormTemplate form2 = new FormTemplate();
        form2.setName("Delivery Inspection");
        form2.setDescription("Inspect incoming deliveries for quality and temperature");
        form2.setSite(site1);
        form2.setCreatedBy(admin);
        form2 = formTemplateRepository.save(form2);

        addFormField(form2, "Supplier Name", FormField.FieldType.TEXT, 0, true, null, null, "Enter supplier name");
        addFormField(form2, "Driver Name", FormField.FieldType.TEXT, 1, false, null, null, "Driver name");
        addFormField(form2, "Product Temperature", FormField.FieldType.TEMPERATURE, 2, false, null, null, null);
        addFormField(form2, "Packaging intact", FormField.FieldType.CHECKBOX, 3, true, null, null, null);
        addFormField(form2, "Labels correct", FormField.FieldType.CHECKBOX, 4, true, null, null, null);
        addFormField(form2, "Condition", FormField.FieldType.DROPDOWN, 5, true, null, null, "Excellent,Good,Fair,Poor");
        addFormField(form2, "Photo Evidence", FormField.FieldType.PHOTO, 6, false, null, null, null);
        addFormField(form2, "Notes", FormField.FieldType.TEXTAREA, 7, false, null, null, "Inspection notes");

        // Suppliers
        Supplier supplier1 = new Supplier();
        supplier1.setName("Fresh Foods NZ");
        supplier1.setCategory("Produce");
        supplier1.setSite(site1);
        supplier1.setContactPerson("John Smith");
        supplier1.setPhone("09 123 4567");
        supplierRepository.save(supplier1);

        Supplier supplier2 = new Supplier();
        supplier2.setName("Meat Direct");
        supplier2.setCategory("Meat");
        supplier2.setSite(site1);
        supplier2.setContactPerson("Jane Wilson");
        supplier2.setPhone("09 987 6543");
        supplierRepository.save(supplier2);

        // Training Module with Quiz
        TrainingModule training = new TrainingModule();
        training.setTitle("Food Safety Basics");
        training.setDescription("Essential food safety practices for kitchen staff");
        training.setContent("<h4>Introduction</h4><p>Food safety is critical in any kitchen. This module covers the basics of temperature control, cross-contamination prevention, and personal hygiene.</p><h4>Key Points</h4><ul><li>Keep cold food below 4°C</li><li>Keep hot food above 60°C</li><li>Wash hands frequently</li><li>Separate raw and cooked foods</li></ul>");
        training.setCategory("Food Safety");
        training.setOrganization(org);
        training.setPassingScore(70);
        training = trainingModuleRepository.save(training);

        QuizQuestion q1 = new QuizQuestion();
        q1.setQuestion("What is the maximum safe temperature for cold storage?");
        q1.setOptions("0°C,2°C,4°C,6°C");
        q1.setCorrectAnswer("4°C");
        q1.setSortOrder(0);
        q1.setTrainingModule(training);
        quizQuestionRepository.save(q1);

        QuizQuestion q2 = new QuizQuestion();
        q2.setQuestion("How long should you wash your hands before handling food?");
        q2.setOptions("5 seconds,10 seconds,20 seconds,30 seconds");
        q2.setCorrectAnswer("20 seconds");
        q2.setSortOrder(1);
        q2.setTrainingModule(training);
        quizQuestionRepository.save(q2);

        QuizQuestion q3 = new QuizQuestion();
        q3.setQuestion("What is the danger zone for bacterial growth?");
        q3.setOptions("0-10°C,5-60°C,60-100°C,Below 0°C");
        q3.setCorrectAnswer("5-60°C");
        q3.setSortOrder(2);
        q3.setTrainingModule(training);
        quizQuestionRepository.save(q3);

        // Temperature readings for last 7 days
        LocalDate today = LocalDate.now();
        Equipment[] equipmentList = {walkInFridge, freezer, displayFridge};
        double[][] ranges = {{1, 4}, {-22, -18}, {2, 5}};

        for (int day = 0; day < 7; day++) {
            LocalDate date = today.minusDays(day);
            for (int i = 0; i < equipmentList.length; i++) {
                int readingsPerDay = 2 + ThreadLocalRandom.current().nextInt(3);
                for (int r = 0; r < readingsPerDay; r++) {
                    double min = ranges[i][0];
                    double max = ranges[i][1];
                    double temp = min + (max - min) * ThreadLocalRandom.current().nextDouble();
                    temp = Math.round(temp * 10.0) / 10.0;

                    TemperatureReading tr = new TemperatureReading();
                    tr.setTemperature(temp);
                    tr.setEquipment(equipmentList[i]);
                    tr.setRecordedBy(staff);
                    tr.setSource("MANUAL");
                    tr.setInRange(temp >= min && temp <= max);
                    tr.setAlert(!(temp >= min && temp <= max));
                    tr.setRecordedAt(LocalDateTime.of(date, LocalTime.of(6 + r * 4, ThreadLocalRandom.current().nextInt(60))));
                    temperatureReadingRepository.save(tr);
                }
            }
        }

        // Sample task completions for recent days
        ScheduledTask[] tasks = {task1, task2, task3};
        User[] completers = {staff, manager, staff};

        for (int day = 0; day < 5; day++) {
            LocalDate dueDate = today.minusDays(day);
            for (int t = 0; t < tasks.length; t++) {
                TaskCompletion tc = new TaskCompletion();
                tc.setScheduledTask(tasks[t]);
                tc.setCompletedBy(completers[t]);
                tc.setDueDate(dueDate);
                tc.setStatus(TaskCompletion.Status.COMPLETED);
                tc.setCompletedAt(LocalDateTime.of(dueDate, LocalTime.of(8 + t, 15)));
                tc.setNotes("Completed as scheduled");
                tc.setPinUsed(completers[t].getPin());
                taskCompletionRepository.save(tc);
            }
        }

        log.info("System initialized with demo data");
    }

    private void addFormField(FormTemplate form, String label, FormField.FieldType type, int sortOrder,
                              boolean required, Double minVal, Double maxVal, String options) {
        FormField field = new FormField();
        field.setLabel(label);
        field.setFieldType(type);
        field.setSortOrder(sortOrder);
        field.setRequired(required);
        field.setFormTemplate(form);
        if (minVal != null) field.setMinValue(minVal);
        if (maxVal != null) field.setMaxValue(maxVal);
        if (options != null) field.setOptions(options);
        formFieldRepository.save(field);
    }
}
