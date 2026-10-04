package com.jobverify;

import com.jobverify.entity.*;
import com.jobverify.repository.*;
import com.jobverify.config.MongoIdGenerator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ApplicantProfileRepository profileRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final VerificationItemRepository verificationItemRepository;
    private final PasswordEncoder passwordEncoder;
    private final MongoIdGenerator mongoIdGenerator;

    public DataSeeder(UserRepository userRepository, ApplicantProfileRepository profileRepository,
                      CompanyRepository companyRepository, JobRepository jobRepository,
                      ApplicationRepository applicationRepository,
                      VerificationItemRepository verificationItemRepository,
                      PasswordEncoder passwordEncoder,
                      MongoIdGenerator mongoIdGenerator) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.verificationItemRepository = verificationItemRepository;
        this.passwordEncoder = passwordEncoder;
        this.mongoIdGenerator = mongoIdGenerator;
    }

    @Override
    public void run(String... args) {
        // Backfill profile documents for applicants registered before profile creation
        // was included in the registration flow.
        userRepository.findByRole(User.Role.APPLICANT).forEach(applicant ->
                profileRepository.findByUser(applicant).orElseGet(() ->
                        profileRepository.save(mongoIdGenerator.assignId(new ApplicantProfile(applicant)))));

        // Only seed if database is empty
        if (userRepository.count() > 0) return;

        // Create HR user
        User hrUser = new User("techhr", "hr@techcorp.demo", passwordEncoder.encode("password123"), User.Role.HR);
        userRepository.save(mongoIdGenerator.assignId(hrUser));

        // Create Company
        Company company = new Company();
        company.setUser(hrUser);
        company.setName("TechCorp Solutions");
        company.setIndustry("Information Technology");
        company.setLocation("Bangalore, Karnataka");
        company.setWebsite("https://techcorp.demo");
        company.setDescription("A leading IT solutions company focused on building innovative software products.");
        company.setSize("50-200");
        companyRepository.save(mongoIdGenerator.assignId(company));

        // Create sample job postings
        Job job1 = new Job();
        job1.setCompany(company);
        job1.setTitle("Software Engineer - Java");
        job1.setDepartment("Engineering");
        job1.setLocation("Bangalore (Hybrid)");
        job1.setJobType("Full-time");
        job1.setSalaryRange("8-14 LPA");
        job1.setDescription("We are looking for a passionate Java developer to join our engineering team. " +
                "You will work on building and maintaining backend services for our enterprise clients.");
        job1.setRequirements("2+ years Java experience. Spring Boot knowledge. MongoDB. REST APIs. " +
                "Good understanding of OOP principles.");
        job1.setRequiredDocuments("Resume, Degree Certificate, Previous Employment Letter");
        job1.setDeadline(LocalDate.now().plusDays(30));
        job1.setStatus(Job.JobStatus.OPEN);
        jobRepository.save(mongoIdGenerator.assignId(job1));

        Job job2 = new Job();
        job2.setCompany(company);
        job2.setTitle("Frontend Developer - React");
        job2.setDepartment("Engineering");
        job2.setLocation("Remote");
        job2.setJobType("Full-time");
        job2.setSalaryRange("6-12 LPA");
        job2.setDescription("Join our frontend team to build modern, responsive web interfaces using React and TypeScript.");
        job2.setRequirements("1+ years React experience. TypeScript. CSS/Tailwind. REST API integration. " +
                "Familiarity with Git.");
        job2.setRequiredDocuments("Resume, Portfolio/GitHub, Degree Certificate");
        job2.setDeadline(LocalDate.now().plusDays(20));
        job2.setStatus(Job.JobStatus.OPEN);
        jobRepository.save(mongoIdGenerator.assignId(job2));

        Job job3 = new Job();
        job3.setCompany(company);
        job3.setTitle("Database Administrator");
        job3.setDepartment("Infrastructure");
        job3.setLocation("Bangalore (On-site)");
        job3.setJobType("Full-time");
        job3.setSalaryRange("7-11 LPA");
        job3.setDescription("Manage, optimize, and secure our MongoDB infrastructure.");
        job3.setRequirements("3+ years MongoDB experience. Backup and recovery. Performance tuning.");
        job3.setRequiredDocuments("Resume, Certifications, Experience Letter");
        job3.setDeadline(LocalDate.now().plusDays(15));
        job3.setStatus(Job.JobStatus.OPEN);
        jobRepository.save(mongoIdGenerator.assignId(job3));

        // Create Applicant users
        User applicant1 = new User("rahul_dev", "rahul@applicant.demo",
                passwordEncoder.encode("password123"), User.Role.APPLICANT);
        userRepository.save(mongoIdGenerator.assignId(applicant1));

        ApplicantProfile profile1 = new ApplicantProfile(applicant1);
        profile1.setFullName("Rahul Sharma");
        profile1.setPhone("+91-9876543210");
        profile1.setAddress("Pune, Maharashtra");
        profile1.setCurrentJobTitle("Junior Java Developer");
        profile1.setTotalExperience("2 years");
        profile1.setSkills("Java, Spring Boot, MongoDB, REST APIs, Git");
        profile1.setBio("Passionate Java developer with experience in building enterprise applications.");
        profile1.setLinkedinUrl("https://linkedin.com/in/rahulsharma-demo");
        profile1.setGithubUrl("https://github.com/rahulsharma-demo");
        profileRepository.save(mongoIdGenerator.assignId(profile1));

        // Create an application with verification items for demo
        Application app1 = new Application();
        app1.setJob(job1);
        app1.setApplicant(applicant1);
        app1.setCoverLetter("I am very interested in this Java developer role. I have 2 years of experience " +
                "working with Spring Boot and MongoDB. I believe my skills are a great match for your requirements.");
        app1.setStatus(Application.ApplicationStatus.UNDER_REVIEW);
        applicationRepository.save(mongoIdGenerator.assignId(app1));

        VerificationItem vi1 = new VerificationItem();
        vi1.setApplication(app1);
        vi1.setItemType("EDUCATION");
        vi1.setSubmittedInfo("B.Tech Computer Science - VIT University, Pune | Graduated: 2022 | CGPA: 8.2");
        vi1.setStatus(VerificationItem.VerificationStatus.PENDING);
        verificationItemRepository.save(mongoIdGenerator.assignId(vi1));

        VerificationItem vi2 = new VerificationItem();
        vi2.setApplication(app1);
        vi2.setItemType("EXPERIENCE");
        vi2.setSubmittedInfo("Junior Java Developer at ABC Tech Pvt Ltd | Jan 2022 - Present | 2 years");
        vi2.setStatus(VerificationItem.VerificationStatus.PENDING);
        verificationItemRepository.save(mongoIdGenerator.assignId(vi2));

        VerificationItem vi3 = new VerificationItem();
        vi3.setApplication(app1);
        vi3.setItemType("RESUME");
        vi3.setSubmittedInfo("Resume submitted via file upload");
        vi3.setStatus(VerificationItem.VerificationStatus.PENDING);
        verificationItemRepository.save(mongoIdGenerator.assignId(vi3));

        // Second applicant
        User applicant2 = new User("priya_frontend", "priya@applicant.demo",
                passwordEncoder.encode("password123"), User.Role.APPLICANT);
        userRepository.save(mongoIdGenerator.assignId(applicant2));

        ApplicantProfile profile2 = new ApplicantProfile(applicant2);
        profile2.setFullName("Priya Nair");
        profile2.setPhone("+91-9988776655");
        profile2.setAddress("Kochi, Kerala");
        profile2.setCurrentJobTitle("React Developer");
        profile2.setTotalExperience("1.5 years");
        profile2.setSkills("React, TypeScript, JavaScript, CSS, REST APIs");
        profile2.setBio("Frontend developer who loves building clean and accessible web interfaces.");
        profileRepository.save(mongoIdGenerator.assignId(profile2));

        Application app2 = new Application();
        app2.setJob(job2);
        app2.setApplicant(applicant2);
        app2.setCoverLetter("I am excited about the Frontend Developer position. I have been working with React " +
                "and TypeScript for over a year and have built multiple production applications.");
        app2.setStatus(Application.ApplicationStatus.PENDING);
        applicationRepository.save(mongoIdGenerator.assignId(app2));

        System.out.println("=== Demo data seeded successfully ===");
        System.out.println("HR Login: techhr / password123");
        System.out.println("Applicant 1: rahul_dev / password123");
        System.out.println("Applicant 2: priya_frontend / password123");
    }
}
