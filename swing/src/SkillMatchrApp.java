import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;
public class SkillMatchrApp extends JFrame {
    public static class JobRequirement {
        String title;
        int minExperience;
        String requiredQualification;
        Set<String> requiredSkills;
        public JobRequirement(String title, int minExp, String qual, String skills) {
            this.title = title;
            this.minExperience = minExp;
            this.requiredQualification = qual.trim().toLowerCase();
            this.requiredSkills = Arrays.stream(skills.split(","))
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
        }
    }
    private static class Resume {
        String name;
        String email;
        String qualification;
        int experience;
        Set<String> skills;
        double matchScore;
        public Resume(String name, String email, String qualification, int experience, String skills) {
            this.name = name;
            this.email = email;
            this.qualification = qualification.trim().toLowerCase();
            this.experience = experience;
            this.skills = Arrays.stream(skills.split(","))
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
            this.matchScore = 0.0;
        }
    }
    public static class MissingSkills {
        String name;
        double score;
        String reason;
        List<String> missingSkills;

        public MissingSkills(String name, double score, String reason, List<String> missingSkills) {
            this.name = name;
            this.score = score;
            this.reason = reason;
            this.missingSkills = missingSkills;
        }
    }
    private static final Map<String, JobRequirement> PREDEFINED_JOBS = new HashMap<>();
    static {
        PREDEFINED_JOBS.put("Junior Java Developer",
                new JobRequirement("Junior Java Developer", 2, "b.tech", "Java, OOP, Git, SQL, Problem Solving"));
        PREDEFINED_JOBS.put("Senior QA Analyst",
                new JobRequirement("Senior QA Analyst", 5, "b.e.", "Selenium, JUnit, Test Automation, Agile, Python"));
        PREDEFINED_JOBS.put("Data Scientist",
                new JobRequirement("Data Scientist", 3, "m.sc", "Python, Pandas, TensorFlow, Statistics, Machine Learning"));
        PREDEFINED_JOBS.put("Frontend Developer",
                new JobRequirement("Frontend Developer", 2, "b.tech", "HTML, CSS, JavaScript, React, UI Design, Responsive Design"));
        PREDEFINED_JOBS.put("Backend Developer",
                new JobRequirement("Backend Developer", 2, "b.tech", "Java, Spring Boot, REST APIs, SQL, Data Structures, Problem Solving"));
        PREDEFINED_JOBS.put("Full Stack Developer",
                new JobRequirement("Full Stack Developer", 3, "b.tech", "JavaScript, React, Node.js, MongoDB, Express, Git, APIs"));
        PREDEFINED_JOBS.put("UI/UX Designer",
                new JobRequirement("UI/UX Designer", 1, "b.des", "Figma, Adobe XD, Wireframing, Prototyping, UX Research, Visual Design"));
        PREDEFINED_JOBS.put("Project Manager",
                new JobRequirement("Project Manager", 5, "mba", "Agile, Scrum, Leadership, Risk Management, Communication, MS Project"));
        PREDEFINED_JOBS.put("DevOps Engineer",
                new JobRequirement("DevOps Engineer", 3, "b.tech", "CI/CD, Jenkins, Docker, Kubernetes, AWS, Linux, Scripting"));
        PREDEFINED_JOBS.put("Database Administrator",
                new JobRequirement("Database Administrator (DBA)", 3, "b.tech", "SQL, Oracle, PostgreSQL, Backup & Recovery, Performance Tuning"));
        PREDEFINED_JOBS.put("Mobile App Developer",
                new JobRequirement("Mobile App Developer", 2, "b.tech", "Java, Kotlin, Flutter, React Native, Android SDK, iOS Development"));
        PREDEFINED_JOBS.put("Machine Learning Engineer",
                new JobRequirement("Machine Learning Engineer", 2, "b.tech", "Python, TensorFlow, Scikit-learn, Data Analysis, Statistics, ML Algorithms"));
        PREDEFINED_JOBS.put("Business Analyst",
                new JobRequirement("Business Analyst", 2, "mba", "Requirement Gathering, SQL, Excel, Documentation, Communication, Analysis"));
        PREDEFINED_JOBS.put("System Administrator",
                new JobRequirement("System Administrator", 2, "b.tech", "Windows Server, Linux, Networking, Troubleshooting, Security"));
        PREDEFINED_JOBS.put("Technical Support Engineer",
                new JobRequirement("Technical Support Engineer", 1, "b.tech", "Troubleshooting, Networking, Customer Support, Windows, Ticketing Tools"));
        PREDEFINED_JOBS.put("Product Manager",
                new JobRequirement("Product Manager", 4, "mba", "Product Roadmap, Market Research, Stakeholder Management, Agile, UX Understanding"));
        PREDEFINED_JOBS.put("Cloud Architect",
                new JobRequirement("Cloud Architect", 5, "b.tech", "AWS, Azure, Cloud Security, Infrastructure Design, DevOps, Networking"));
        PREDEFINED_JOBS.put("Cybersecurity Specialist",
                new JobRequirement("Cybersecurity Specialist", 3, "b.tech", "Network Security, Penetration Testing, Firewalls, Incident Response, Risk Assessment"));
    }
    private JobRequirement currentRequirements;
    private List<Resume> allResumes = new ArrayList<>();
    private final JTabbedPane mainTabbedPane = new JTabbedPane();
    private JPanel requirementsPanel;
    private JPanel shortlistPanel;
    private JPanel resumeManagementPanel;
    private List<MissingSkills> unshortlistedAnalysis = new ArrayList<>();
    private JComboBox<String> predefinedJobSelector;
    private JTextField titleField = new JTextField(20);
    private JTextField minExpField = new JTextField("0", 5);
    private JTextField qualificationField = new JTextField(20);
    private JTextArea skillsArea = new JTextArea("Java, Swing, OOP, Problem Solving", 5, 20);
    private JButton processButton = new JButton("Analyze & Shortlist Resumes");
    private JTextField resumeNameField = new JTextField(15);
    private JTextField resumeEmailField = new JTextField(15);
    private JTextField resumeQualificationField = new JTextField(15);
    private JTextField resumeExperienceField = new JTextField(5);
    private JTextField resumeSkillsField = new JTextField(30);
    private JButton addResumeButton = new JButton("Add Resume");
    private JButton loadFromFileButton = new JButton("Load Resumes from File");
    private DefaultTableModel loadedResumesTableModel;
    private JTable loadedResumesTable;
    private JLabel resumeCountLabel = new JLabel("Resumes loaded: 0");
    private DefaultTableModel tableModel;
    private JTable resultTable;
    private JButton viewUnshortlistedButton = new JButton("View Unshortlisted Analysis");
    public SkillMatchrApp() {
        setTitle("SkillMatchr: Automated Resume Shortlister");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        requirementsPanel = createRequirementsPanel();
        resumeManagementPanel = createResumeManagementPanel();
        shortlistPanel = createShortlistPanel();
        mainTabbedPane.addTab("1. Define Job Requirements", requirementsPanel);
        mainTabbedPane.addTab("2. Add & Manage Resumes", resumeManagementPanel);
        mainTabbedPane.addTab("3. View Shortlist Report", shortlistPanel);
        processButton.addActionListener(this::processShortlisting);
        addResumeButton.addActionListener(this::addResumeFromFields);
        loadFromFileButton.addActionListener(this::loadFromFile);
        viewUnshortlistedButton.addActionListener(this::showUnshortlistedFrame);
        add(mainTabbedPane);
        setVisible(true);
        initializeDummyResumes();
    }
    private void showUnshortlistedFrame(ActionEvent e) {
        if (currentRequirements == null) {
            JOptionPane.showMessageDialog(this, "Please define job requirements and analyze resumes first.", "Analysis Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new UnshortlistedFrame(unshortlistedAnalysis, currentRequirements);
    }
    private void addField(JPanel panel, GridBagConstraints gbc, int y, String labelText, JComponent component) {
        gbc.gridy = y;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(labelText), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        if (component instanceof JScrollPane) {
            gbc.gridheight = 2;
            gbc.fill = GridBagConstraints.BOTH;
        } else {
            gbc.gridheight = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
        }
        panel.add(component, gbc);
    }
    private void handlePredefinedSelection(ActionEvent e) {
        String selectedTitle = (String) predefinedJobSelector.getSelectedItem();
        if (selectedTitle == null || selectedTitle.startsWith("---")) {
            titleField.setText("");
            minExpField.setText("0");
            qualificationField.setText("");
            skillsArea.setText("");
        } else {
            JobRequirement req = PREDEFINED_JOBS.get(selectedTitle);
            if (req != null) {
                titleField.setText(req.title);
                minExpField.setText(String.valueOf(req.minExperience));
                qualificationField.setText(req.requiredQualification.toUpperCase());
                skillsArea.setText(String.join(", ", req.requiredSkills));
            }
        }
    }
    private JPanel createRequirementsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        String[] jobTitles = PREDEFINED_JOBS.keySet().toArray(new String[0]);
        String[] comboBoxItems = new String[jobTitles.length + 1];
        comboBoxItems[0] = "--- Select a Predefined Role ---";
        System.arraycopy(jobTitles, 0, comboBoxItems, 1, jobTitles.length);

        predefinedJobSelector = new JComboBox<>(comboBoxItems);
        predefinedJobSelector.setFont(new Font("SansSerif", Font.BOLD, 14));
        predefinedJobSelector.addActionListener(this::handlePredefinedSelection);

        selectorPanel.add(new JLabel("Select Role Template:"));
        selectorPanel.add(predefinedJobSelector);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(new JLabel("<html><h1 style='color: #2c3e50;'>1. Define Job Requirements</h1>"
                + "<p>Enter the role criteria, or select a template below. Then add resumes in Tab 2 before processing.</p></html>"), BorderLayout.NORTH);
        northPanel.add(selectorPanel, BorderLayout.CENTER);


        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        addField(formPanel, gbc, 0, "Job Title:", titleField);
        addField(formPanel, gbc, 1, "Min. Experience (Years):", minExpField);
        addField(formPanel, gbc, 2, "Required Qualification (e.g., b.tech):", qualificationField);

        JScrollPane skillsScrollPane = new JScrollPane(skillsArea);
        skillsScrollPane.setPreferredSize(new Dimension(300, 100));
        addField(formPanel, gbc, 3, "Required Skills (Comma-separated):", skillsScrollPane);

        panel.add(northPanel, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.add(processButton);
        panel.add(southPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createResumeManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel inputFormPanel = new JPanel(new GridBagLayout());
        inputFormPanel.setBorder(BorderFactory.createTitledBorder("Add New Resume Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0; gbc.gridx = 0; inputFormPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; inputFormPanel.add(resumeNameField, gbc);
        gbc.gridx = 2; inputFormPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3; inputFormPanel.add(resumeEmailField, gbc);

        gbc.gridy = 1; gbc.gridx = 0; inputFormPanel.add(new JLabel("Qualification:"), gbc);
        gbc.gridx = 1; inputFormPanel.add(resumeQualificationField, gbc);
        gbc.gridx = 2; inputFormPanel.add(new JLabel("Experience (Yrs):"), gbc);
        gbc.gridx = 3; inputFormPanel.add(resumeExperienceField, gbc);

        gbc.gridy = 2; gbc.gridx = 0; inputFormPanel.add(new JLabel("Skills (comma-sep):"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; inputFormPanel.add(resumeSkillsField, gbc);

        gbc.gridy = 3; gbc.gridx = 1; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        inputFormPanel.add(addResumeButton, gbc);
        gbc.gridx = 2;
        inputFormPanel.add(loadFromFileButton, gbc);

        String[] columnNames = {"Name", "Qualification", "Experience (Yrs)", "Skills Summary"};
        loadedResumesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int intColumn) { return false; }
        };
        loadedResumesTable = new JTable(loadedResumesTableModel);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(resumeCountLabel, BorderLayout.WEST);
        bottomPanel.add(new JButton(new AbstractAction("Clear All Resumes") {
            @Override
            public void actionPerformed(ActionEvent e) {
                allResumes.clear();
                updateLoadedResumesTable();
            }
        }), BorderLayout.EAST);

        panel.add(new JLabel("<html><h1 style='color: #2c3e50;'>2. Add & Manage Resumes</h1>"
                + "<p>Enter candidate details one by one and click 'Add Resume', or load a batch from a file.</p></html>"), BorderLayout.NORTH);
        panel.add(inputFormPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(loadedResumesTable), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void initializeDummyResumes() {
        try {
            allResumes.add(new Resume("Sandeep", "sandy@ex.com", "B.Tech", 5, "Java, Spring Boot, SQL, OOP"));
            allResumes.add(new Resume("Vignesh", "charlie@ex.com", "M.Tech", 8, "Java, Swing, Multithreading, Problem Solving"));
            allResumes.add(new Resume("Abhi", "eve@ex.com", "B.E.", 4, "Java, Spring, Git, Problem Solving"));
            allResumes.add(new Resume("Bob", "bob@ex.com", "B.E.", 3, "Python, Django, HTML, CSS"));
        } catch (Exception e) {
            System.err.println("Error initializing dummy resumes: " + e.getMessage());
        }

        updateLoadedResumesTable();
    }


    private void addResumeFromFields(ActionEvent e) {
        String name = resumeNameField.getText().trim();
        String email = resumeEmailField.getText().trim();
        String qualification = resumeQualificationField.getText().trim();
        String expText = resumeExperienceField.getText().trim();
        String skills = resumeSkillsField.getText().trim();
        int experience;

        if (name.isEmpty() || email.isEmpty() || qualification.isEmpty() || expText.isEmpty() || skills.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All resume fields must be filled out.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            experience = Integer.parseInt(expText);
            if (experience < 0) {
                JOptionPane.showMessageDialog(this,
                        "Experience must be a non-negative number.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Experience must be a valid number.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        allResumes.add(new Resume(name, email, qualification, experience, skills));

        updateLoadedResumesTable();

        resumeNameField.setText("");
        resumeEmailField.setText("");
        resumeQualificationField.setText("");
        resumeExperienceField.setText("");
        resumeSkillsField.setText("");

        JOptionPane.showMessageDialog(this, "Resume for " + name + " added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadFromFile(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Resume Data File (CSV/Text)");
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            int newResumes = parseResumesFromFile(selectedFile);

            if (newResumes > 0) {
                updateLoadedResumesTable();
                JOptionPane.showMessageDialog(this,
                        newResumes + " resumes loaded successfully from " + selectedFile.getName(),
                        "File Load Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "No valid resumes found in the selected file.",
                        "File Load Warning", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private int parseResumesFromFile(File file) {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            br.mark(1024);
            if ((line = br.readLine()) != null && line.trim().toLowerCase().startsWith("name,email")) {
            } else {
                br.reset();
            }


            while ((line = br.readLine()) != null) {
                String name = "";
                String email = "";
                String qualification = "";
                String expText = "";
                String skills = "";

                String[] parts = line.split(",", -1);

                if (parts.length >= 4) {
                    name = parts[0].trim();
                    email = parts[1].trim();
                    qualification = parts[2].trim();
                    expText = parts[3].trim();

                    if (parts.length >= 5) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 4; i < parts.length; i++) {
                            if (i > 4) {
                                sb.append(",");
                            }
                            sb.append(parts[i]);
                        }
                        skills = sb.toString().trim();
                    }
                } else {
                    continue;
                }

                try {
                    int experience = Integer.parseInt(expText);

                    if (!name.isEmpty() && experience >= 0 && !qualification.isEmpty() && !skills.isEmpty()) {
                        allResumes.add(new Resume(name, email, qualification, experience, skills));
                        count++;
                    }
                } catch (NumberFormatException ex) {
                    System.err.println("Skipping line due to invalid experience format or missing field: " + line);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading file: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
        return count;
    }

    private void updateLoadedResumesTable() {
        loadedResumesTableModel.setRowCount(0);

        for (Resume r : allResumes) {
            String skillsSummary = r.skills.size() > 5
                    ? String.join(", ", r.skills.stream().limit(5).collect(Collectors.toList())) + ", ..."
                    : String.join(", ", r.skills);

            loadedResumesTableModel.addRow(new Object[]{
                    r.name,
                    r.qualification.toUpperCase(),
                    r.experience,
                    skillsSummary
            });
        }

        resumeCountLabel.setText("Resumes loaded: " + allResumes.size());
    }

    private JPanel createShortlistPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columnNames = {"Score (%)", "Name", "Experience (Yrs)", "Qualification", "Matching Skills"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Double.class : super.getColumnClass(column);
            }
        };
        resultTable = new JTable(tableModel);
        resultTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(resultTable);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.add(viewUnshortlistedButton);

        panel.add(new JLabel("<html><h1 style='color: #2c3e50;'>3. Shortlist Report</h1>"
                + "<p>Candidates who met the minimum criteria (Score >= 50%) are listed below.</p></html>"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void processShortlisting(ActionEvent e) {
        if (allResumes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please add resumes first in the 'Add & Manage Resumes' tab (Tab 2).",
                    "Input Required", JOptionPane.WARNING_MESSAGE);
            mainTabbedPane.setSelectedIndex(1);
            return;
        }

        if (!validateAndCaptureRequirements()) {
            return;
        }

        List<Resume> scoredResumes = scoreAllResumes();
        List<Resume> shortlistedCandidates = filterAndSortResumes(scoredResumes, 50.0);

        prepareUnshortlistedAnalysis(scoredResumes, shortlistedCandidates);

        updateShortlistTable(shortlistedCandidates);

        mainTabbedPane.setSelectedIndex(2);
    }

    private void prepareUnshortlistedAnalysis(List<Resume> allScoredResumes, List<Resume> shortlisted) {
        unshortlistedAnalysis.clear();
        Set<String> shortlistedNames = shortlisted.stream()
                .map(r -> r.name)
                .collect(Collectors.toSet());

        for (Resume r : allScoredResumes) {
            if (!shortlistedNames.contains(r.name)) {
                List<String> missingSkills = currentRequirements.requiredSkills.stream()
                        .filter(reqSkill -> !r.skills.contains(reqSkill))
                        .collect(Collectors.toList());

                String reason = "Scored below 50%";
                if (r.experience < currentRequirements.minExperience) {
                    reason += String.format(" (Experience gap: needs %d years, has %d)",
                            currentRequirements.minExperience, r.experience);
                }
                if (!r.qualification.contains(currentRequirements.requiredQualification)) {
                    reason += String.format(" (Qualification mismatch: expected '%s', found '%s')",
                            currentRequirements.requiredQualification.toUpperCase(), r.qualification.toUpperCase());
                }

                unshortlistedAnalysis.add(new MissingSkills(
                        r.name,
                        r.matchScore,
                        reason,
                        missingSkills
                ));
            }
        }
    }

    private boolean validateAndCaptureRequirements() {
        String title = titleField.getText().trim();
        String minExpText = minExpField.getText().trim();
        String qualification = qualificationField.getText().trim();
        String skills = skillsArea.getText().trim();
        int minExp;

        if (title.isEmpty() || minExpText.isEmpty() || qualification.isEmpty() || skills.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All fields must be filled out to define the job requirements.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try {
            minExp = Integer.parseInt(minExpText);
            if (minExp < 0) {
                JOptionPane.showMessageDialog(this,
                        "Minimum experience must be a non-negative number.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Minimum experience must be a valid number.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        currentRequirements = new JobRequirement(title, minExp, qualification, skills);
        JOptionPane.showMessageDialog(this,
                "Job requirements saved successfully for: " + title,
                "Success", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }

    private List<Resume> scoreAllResumes() {
        if (currentRequirements == null) return new ArrayList<>();

        for (Resume resume : allResumes) {
            resume.matchScore = 0.0;
        }

        double maxPossibleSkillScore = currentRequirements.requiredSkills.size() * 10;
        double maxScore = 50 + maxPossibleSkillScore;

        for (Resume resume : allResumes) {
            double rawScore = 0.0;

            for (String reqSkill : currentRequirements.requiredSkills) {
                if (resume.skills.contains(reqSkill)) {
                    rawScore += 10;
                }
            }

            if (resume.qualification.contains(currentRequirements.requiredQualification)) {
                rawScore += 20;
            }

            if (resume.experience >= currentRequirements.minExperience) {
                rawScore += 30;
                rawScore += Math.min((resume.experience - currentRequirements.minExperience) * 5, 20);
            }
            if (maxScore > 0) {
                resume.matchScore = Math.min((rawScore / maxScore) * 100, 100.0);
            } else {
                resume.matchScore = 100.0;
            }
            resume.matchScore = Math.round(resume.matchScore * 100.0) / 100.0;
        }


        return allResumes;
    }


    private List<Resume> filterAndSortResumes(List<Resume> scoredResumes, double minThreshold) {
        List<Resume> shortlist = scoredResumes.stream()
                .filter(r -> r.matchScore >= minThreshold)
                .collect(Collectors.toList());

        shortlist.sort(Comparator.comparingDouble((Resume r) -> r.matchScore).reversed());

        return shortlist;
    }

    private void updateShortlistTable(List<Resume> shortlistedCandidates) {
        tableModel.setRowCount(0);

        if (shortlistedCandidates.isEmpty()) {
            tableModel.addRow(new Object[] { 0.0, "No candidates met the minimum shortlisting threshold (50%)", "-", "-", "-" });
            return;
        }

        for (Resume r : shortlistedCandidates) {
            List<String> matchingSkills = r.skills.stream()
                    .filter(s -> currentRequirements.requiredSkills.contains(s))
                    .collect(Collectors.toList());

            tableModel.addRow(new Object[]{
                    r.matchScore,
                    r.name,
                    r.experience,
                    r.qualification.toUpperCase(),
                    String.join(", ", matchingSkills)
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SkillMatchrApp::new);
    }
}
class UnshortlistedFrame extends JFrame {

    private final DefaultTableModel tableModel;

    public UnshortlistedFrame(List<SkillMatchrApp.MissingSkills> analysis, SkillMatchrApp.JobRequirement requirements) {
        setTitle("Unshortlisted Candidate Analysis - Job: " + requirements.title);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(new JLabel("<html><h2 style='color: #a04000; margin-left: 10px;'>Detailed Rejection Reasons (Score < 50%)</h2>"
                        + "<p style='margin-left: 10px;'>Analyze why candidates were not shortlisted and what skills were missing.</p></html>"),
                BorderLayout.NORTH);
        String[] columnNames = {"Score (%)", "Candidate Name", "Primary Rejection Reason", "Missing Required Skills"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Double.class : super.getColumnClass(column);
            }
        };
        JTable analysisTable = new JTable(tableModel);
        analysisTable.setAutoCreateRowSorter(true);

        if (analysis.isEmpty()) {
            tableModel.addRow(new Object[] { 0.0, "All candidates were shortlisted!", "", "" });
        } else {
            for (SkillMatchrApp.MissingSkills ms : analysis) {
                tableModel.addRow(new Object[]{
                        ms.score,
                        ms.name,
                        ms.reason,
                        ms.missingSkills.isEmpty() ? "None (Score low due to Exp/Qual)" : String.join(", ", ms.missingSkills)
                });
            }
        }

        add(new JScrollPane(analysisTable), BorderLayout.CENTER);
        setVisible(true);
    }
}