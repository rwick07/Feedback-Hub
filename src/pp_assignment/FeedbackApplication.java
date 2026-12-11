package pp_assignment;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Feedback Hub - a polished Java Swing feedback collection application.
 * Data is held in memory during the current session. Use Export CSV to save it.
 */
public class FeedbackApplication extends JFrame {

    // ------------------------------ DATA ------------------------------
    private final ArrayList<Feedback> feedbackList = new ArrayList<>();
    private boolean darkMode = false;
    private String currentPage = "form";

    // ------------------------------ THEME -----------------------------
    private Color pageBg, surface, surfaceAlt, text, muted, border, primary,
            primaryHover, sidebarBg, sidebarText, fieldBg, success, warning;

    // ------------------------------ UI STATE --------------------------
    private CardLayout pageLayout;
    private JPanel pageHost, sidebar, root;
    private JButton formNav, dashboardNav, themeButton;
    private JTextField nameField, searchField;
    private JTextArea commentsArea;
    private StarPicker servicePicker, experiencePicker, overallPicker;
    private JLabel formMessage, totalValue, averageValue, serviceValue,
            experienceValue, satisfactionValue, toastLabel;
    private JPanel toastPanel;
    private DefaultTableModel tableModel;
    private JTable feedbackTable;
    private RatingDistribution chart;
    private JLabel dashboardSubtitle;

    public FeedbackApplication() {
        setTitle("Feedback Hub | Customer Experience");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 650));
        setSize(1180, 800);
        setLocationRelativeTo(null);
        applyPalette();
        buildApplication();
    }

    private void applyPalette() {
        if (darkMode) {
            pageBg = new Color(18, 25, 39);
            surface = new Color(29, 39, 57);
            surfaceAlt = new Color(37, 49, 70);
            text = new Color(235, 240, 248);
            muted = new Color(164, 177, 198);
            border = new Color(57, 71, 94);
            primary = new Color(91, 151, 245);
            primaryHover = new Color(67, 128, 224);
            sidebarBg = new Color(17, 29, 49);
            sidebarText = new Color(213, 224, 241);
            fieldBg = new Color(23, 33, 51);
            success = new Color(87, 201, 151);
            warning = new Color(246, 190, 91);
        } else {
            pageBg = new Color(244, 247, 252);
            surface = Color.WHITE;
            surfaceAlt = new Color(248, 250, 254);
            text = new Color(37, 50, 72);
            muted = new Color(112, 126, 148);
            border = new Color(225, 231, 240);
            primary = new Color(48, 105, 190);
            primaryHover = new Color(34, 82, 155);
            sidebarBg = new Color(23, 42, 74);
            sidebarText = new Color(224, 233, 247);
            fieldBg = new Color(250, 252, 255);
            success = new Color(35, 145, 101);
            warning = new Color(185, 128, 28);
        }
    }

    // ------------------------------ APP SHELL -------------------------
    private void buildApplication() {
        root = new JPanel(new BorderLayout());
        root.setBackground(pageBg);
        setContentPane(root);

        sidebar = buildSidebar();
        root.add(sidebar, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(pageBg);
        right.add(buildTopbar(), BorderLayout.NORTH);

        pageLayout = new CardLayout();
        pageHost = new JPanel(pageLayout);
        pageHost.setBackground(pageBg);
        pageHost.add(buildFeedbackPage(), "form");
        pageHost.add(buildDashboardPage(), "dashboard");
        right.add(pageHost, BorderLayout.CENTER);
        root.add(right, BorderLayout.CENTER);

        toastPanel = new JPanel(new BorderLayout());
        toastPanel.setOpaque(true);
        toastPanel.setBackground(darkMode ? new Color(35, 112, 87) : new Color(225, 247, 237));
        toastPanel.setBorder(new EmptyBorder(11, 18, 11, 18));
        toastLabel = new JLabel(" ");
        toastLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        toastLabel.setForeground(darkMode ? Color.WHITE : new Color(27, 111, 78));
        toastPanel.add(toastLabel, BorderLayout.CENTER);
        toastPanel.setVisible(false);
        root.add(toastPanel, BorderLayout.SOUTH);

        showPage(currentPage);
        refreshDashboard();
    }

    private JPanel buildSidebar() {
        JPanel panel = new JPanel();
        panel.setBackground(sidebarBg);
        panel.setPreferredSize(new Dimension(218, 100));
        panel.setBorder(new EmptyBorder(24, 15, 18, 15));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel brandMark = new JLabel("FH");
        brandMark.setOpaque(true);
        brandMark.setBackground(new Color(55, 111, 194));
        brandMark.setForeground(Color.WHITE);
        brandMark.setFont(new Font("Segoe UI", Font.BOLD, 19));
        brandMark.setHorizontalAlignment(SwingConstants.CENTER);
        brandMark.setPreferredSize(new Dimension(43, 43));
        brandMark.setMaximumSize(new Dimension(43, 43));
        brandMark.setBorder(new EmptyBorder(8, 8, 8, 8));

        JLabel brand = new JLabel("Feedback Hub");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel tagline = new JLabel("CUSTOMER INSIGHTS");
        tagline.setForeground(new Color(151, 174, 207));
        tagline.setFont(new Font("Segoe UI", Font.BOLD, 9));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);
        brandRow.add(brandMark);
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.add(brand);
        brandText.add(Box.createVerticalStrut(3));
        brandText.add(tagline);
        brandRow.add(brandText);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(brandRow);
        panel.add(Box.createVerticalStrut(42));

        JLabel menuLabel = new JLabel("WORKSPACE");
        menuLabel.setForeground(new Color(137, 159, 190));
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 9));
        menuLabel.setBorder(new EmptyBorder(0, 10, 10, 0));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(menuLabel);

        formNav = navButton("✎", "Give Feedback");
        dashboardNav = navButton("▦", "Insights Dashboard");
        formNav.addActionListener(e -> showPage("form"));
        dashboardNav.addActionListener(e -> showPage("dashboard"));
        panel.add(formNav);
        panel.add(Box.createVerticalStrut(7));
        panel.add(dashboardNav);
        panel.add(Box.createVerticalGlue());

        JPanel note = new JPanel();
        note.setOpaque(true);
        note.setBackground(new Color(31, 55, 91));
        note.setBorder(new EmptyBorder(13, 12, 13, 12));
        note.setLayout(new BoxLayout(note, BoxLayout.Y_AXIS));
        JLabel noteTitle = new JLabel("Your voice matters");
        noteTitle.setForeground(Color.WHITE);
        noteTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel noteBody = new JLabel("<html><div style='width:145px'>Every response helps us create a better experience.</div></html>");
        noteBody.setForeground(new Color(190, 207, 231));
        noteBody.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        note.add(noteTitle);
        note.add(Box.createVerticalStrut(6));
        note.add(noteBody);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(note);

        JLabel version = new JLabel("FEEDBACK HUB  •  DESKTOP");
        version.setForeground(new Color(121, 146, 180));
        version.setFont(new Font("Segoe UI", Font.PLAIN, 8));
        version.setBorder(new EmptyBorder(17, 3, 0, 0));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(version);
        return panel;
    }

    private JButton navButton(String symbol, String label) {
        JButton button = new JButton("  " + symbol + "     " + label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(sidebarText);
        button.setBackground(sidebarBg);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(13, 10, 13, 8));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);
        return button;
    }

    private JPanel buildTopbar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(surface);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, border),
                new EmptyBorder(15, 25, 15, 25)));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Customer Feedback Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(text);
        JLabel subtitle = new JLabel("Collect responses. Understand experiences. Improve continuously.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(muted);
        heading.add(title);
        heading.add(Box.createVerticalStrut(3));
        heading.add(subtitle);

        themeButton = new JButton(darkMode ? "☀  Light mode" : "☾  Dark mode");
        styleOutlineButton(themeButton);
        themeButton.addActionListener(e -> toggleTheme());
        top.add(heading, BorderLayout.CENTER);
        top.add(themeButton, BorderLayout.EAST);
        return top;
    }

    private void showPage(String page) {
        currentPage = page;
        pageLayout.show(pageHost, page);
        setNavSelected(formNav, "form".equals(page));
        setNavSelected(dashboardNav, "dashboard".equals(page));
        if ("dashboard".equals(page)) refreshDashboard();
    }

    private void setNavSelected(JButton button, boolean selected) {
        if (button == null) return;
        button.setBackground(selected ? new Color(48, 91, 151) : sidebarBg);
        button.setForeground(Color.WHITE);
    }

    // ------------------------------ FEEDBACK PAGE ---------------------
    private JPanel buildFeedbackPage() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(pageBg);
        page.setBorder(new EmptyBorder(24, 25, 24, 25));

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        JPanel intro = new JPanel(new BorderLayout());
        intro.setOpaque(false);
        JLabel title = new JLabel("Share your experience");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(text);
        JLabel subtitle = new JLabel("A few moments of your time can make a meaningful difference.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(muted);
        JPanel introText = new JPanel();
        introText.setOpaque(false);
        introText.setLayout(new BoxLayout(introText, BoxLayout.Y_AXIS));
        introText.add(title);
        introText.add(Box.createVerticalStrut(5));
        introText.add(subtitle);
        intro.add(introText, BorderLayout.CENTER);

        SurfacePanel formCard = new SurfacePanel(18, surface, border);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(20, 23, 18, 23));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 5, 6, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        addForm(formCard, section("01   YOUR DETAILS"), c, 0, row++, 2, 1);
        addForm(formCard, fieldLabel("Name"), c, 0, row, 1, 0);
        nameField = new JTextField();
        styleInput(nameField);
        nameField.setPreferredSize(new Dimension(350, 39));
        nameField.setToolTipText("Enter your name");
        addForm(formCard, nameField, c, 1, row++, 1, 1);

        addForm(formCard, section("02   RATE YOUR EXPERIENCE"), c, 0, row++, 2, 1);
        JLabel ratingHint = new JLabel("Select one star rating for each category. 1 = Poor and 5 = Excellent.");
        ratingHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        ratingHint.setForeground(muted);
        addForm(formCard, ratingHint, c, 0, row++, 2, 1);

        servicePicker = new StarPicker();
        experiencePicker = new StarPicker();
        overallPicker = new StarPicker();
        addRatingRow(formCard, c, row++, "Service Quality", servicePicker);
        addRatingRow(formCard, c, row++, "User Experience", experiencePicker);
        addRatingRow(formCard, c, row++, "Overall Satisfaction", overallPicker);

        addForm(formCard, section("03   ANYTHING ELSE?"), c, 0, row++, 2, 1);
        commentsArea = new JTextArea(3, 30);
        commentsArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        commentsArea.setForeground(text);
        commentsArea.setBackground(fieldBg);
        commentsArea.setCaretColor(primary);
        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);
        commentsArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane commentsScroll = new JScrollPane(commentsArea);
        commentsScroll.setBorder(new LineBorder(border, 1, true));
        commentsScroll.setPreferredSize(new Dimension(450, 75));
        addForm(formCard, commentsScroll, c, 0, row++, 2, 1);

        formMessage = new JLabel(" ");
        formMessage.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        formMessage.setForeground(success);
        addForm(formCard, formMessage, c, 0, row++, 2, 1);

        JButton submit = primaryButton("Submit feedback  →");
        JButton clear = secondaryButton("Clear form");
        JButton dashboard = secondaryButton("View dashboard");
        submit.addActionListener(e -> submitFeedback());
        clear.addActionListener(e -> clearForm());
        dashboard.addActionListener(e -> showPage("dashboard"));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 9, 2));
        actions.setOpaque(false);
        actions.add(submit);
        actions.add(clear);
        actions.add(dashboard);
        addForm(formCard, actions, c, 0, row, 2, 1);

        content.add(intro, BorderLayout.NORTH);
        content.add(formCard, BorderLayout.CENTER);
        GridBagConstraints outer = new GridBagConstraints();
        outer.gridx = 0;
        outer.gridy = 0;
        outer.weightx = 1;
        outer.weighty = 0;
        outer.fill = GridBagConstraints.HORIZONTAL;
        outer.anchor = GridBagConstraints.NORTH;
        page.add(content, outer);
        return page;
    }

    private void addRatingRow(JPanel panel, GridBagConstraints c, int row,
                              String label, StarPicker picker) {
        addForm(panel, fieldLabel(label), c, 0, row, 1, 0);
        addForm(panel, picker, c, 1, row, 1, 1);
    }

    private void addForm(JPanel panel, Component component, GridBagConstraints c,
                         int x, int y, int width, double weightX) {
        c.gridx = x; c.gridy = y; c.gridwidth = width;
        c.weightx = weightX; c.weighty = 0;
        panel.add(component, c);
    }

    private JLabel section(String value) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(primary);
        label.setBorder(new EmptyBorder(5, 0, 0, 0));
        return label;
    }

    private JLabel fieldLabel(String value) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(text);
        return label;
    }

    private void styleInput(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setForeground(text);
        field.setBackground(fieldBg);
        field.setCaretColor(primary);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(border, 1, true), new EmptyBorder(8, 11, 8, 11)));
    }

    // ------------------------------ FORM LOGIC ------------------------
    private void submitFeedback() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            formMessage.setForeground(new Color(205, 83, 83));
            formMessage.setText("Please enter your name before submitting.");
            nameField.requestFocusInWindow();
            return;
        }
        int service = servicePicker.getRating();
        int experience = experiencePicker.getRating();
        int overall = overallPicker.getRating();
        if (service == 0 || experience == 0 || overall == 0) {
            formMessage.setForeground(new Color(205, 83, 83));
            formMessage.setText("Please rate all three categories to continue.");
            return;
        }
        Feedback feedback = new Feedback(name, service, experience, overall,
                commentsArea.getText().trim());
        feedbackList.add(feedback);
        clearFormFields();
        formMessage.setForeground(success);
        formMessage.setText("✓  Thank you! Your feedback has been recorded.");
        refreshDashboard();
        showToast("Feedback submitted successfully. Thank you, " + name + "!");
        showPage("dashboard");
    }

    private void clearForm() {
        clearFormFields();
        formMessage.setForeground(muted);
        formMessage.setText("The form has been cleared. You can start again.");
    }

    private void clearFormFields() {
        nameField.setText("");
        commentsArea.setText("");
        servicePicker.setRating(0);
        experiencePicker.setRating(0);
        overallPicker.setRating(0);
    }

    // ------------------------------ DASHBOARD -------------------------
    private JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 15));
        page.setBackground(pageBg);
        page.setBorder(new EmptyBorder(20, 23, 20, 23));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Insights overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(text);
        dashboardSubtitle = new JLabel("Your feedback data at a glance.");
        dashboardSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dashboardSubtitle.setForeground(muted);
        headingText.add(title);
        headingText.add(Box.createVerticalStrut(4));
        headingText.add(dashboardSubtitle);

        JButton export = primaryButton("↓  Export CSV");
        export.addActionListener(e -> exportCsv());
        heading.add(headingText, BorderLayout.CENTER);
        heading.add(export, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 5, 11, 0));
        stats.setOpaque(false);
        totalValue = new JLabel("0");
        averageValue = new JLabel("0.00");
        serviceValue = new JLabel("0.00");
        experienceValue = new JLabel("0.00");
        satisfactionValue = new JLabel("0.00");
        stats.add(statCard("TOTAL RESPONSES", totalValue, "Submissions"));
        stats.add(statCard("OVERALL AVERAGE", averageValue, "Out of 5.00"));
        stats.add(statCard("SERVICE QUALITY", serviceValue, "Average score"));
        stats.add(statCard("USER EXPERIENCE", experienceValue, "Average score"));
        stats.add(statCard("SATISFACTION", satisfactionValue, "Average score"));

        JPanel upper = new JPanel(new BorderLayout(0, 14));
        upper.setOpaque(false);
        upper.add(heading, BorderLayout.NORTH);
        upper.add(stats, BorderLayout.CENTER);

        SurfacePanel historyCard = new SurfacePanel(16, surface, border);
        historyCard.setLayout(new BorderLayout(0, 11));
        historyCard.setBorder(new EmptyBorder(14, 15, 14, 15));
        JPanel historyHeading = new JPanel(new BorderLayout(10, 0));
        historyHeading.setOpaque(false);
        JLabel historyTitle = new JLabel("Feedback responses");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        historyTitle.setForeground(text);
        searchField = new JTextField(18);
        searchField.setToolTipText("Search by name or comment");
        styleInput(searchField);
        searchField.putClientProperty("JTextField.placeholderText", "Search feedback...");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });
        historyHeading.add(historyTitle, BorderLayout.WEST);
        historyHeading.add(searchField, BorderLayout.EAST);

        String[] columns = {"CUSTOMER", "SERVICE", "EXPERIENCE", "OVERALL", "COMMENTS", "SUBMITTED"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        feedbackTable = new JTable(tableModel);
        styleTable(feedbackTable);
        feedbackTable.getColumnModel().getColumn(0).setPreferredWidth(115);
        feedbackTable.getColumnModel().getColumn(4).setPreferredWidth(230);
        feedbackTable.getColumnModel().getColumn(5).setPreferredWidth(145);
        JScrollPane tableScroll = new JScrollPane(feedbackTable);
        tableScroll.setBorder(new LineBorder(border, 1, true));
        tableScroll.getViewport().setBackground(surface);
        historyCard.add(historyHeading, BorderLayout.NORTH);
        historyCard.add(tableScroll, BorderLayout.CENTER);

        SurfacePanel chartCard = new SurfacePanel(16, surface, border);
        chartCard.setLayout(new BorderLayout(0, 9));
        chartCard.setBorder(new EmptyBorder(13, 15, 13, 15));
        JLabel chartTitle = new JLabel("Overall rating distribution");
        chartTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chartTitle.setForeground(text);
        chart = new RatingDistribution();
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, historyCard, chartCard);
        split.setResizeWeight(0.68);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setContinuousLayout(true);

        page.add(upper, BorderLayout.NORTH);
        page.add(split, BorderLayout.CENTER);
        return page;
    }

    private JPanel statCard(String heading, JLabel value, String caption) {
        SurfacePanel card = new SurfacePanel(14, surface, border);
        card.setLayout(new BorderLayout(2, 4));
        card.setBorder(new EmptyBorder(12, 7, 11, 7));
        JLabel title = new JLabel(heading, SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 8));
        title.setForeground(muted);
        value.setFont(new Font("Segoe UI", Font.BOLD, 24));
        value.setForeground(primary);
        value.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel note = new JLabel(caption, SwingConstants.CENTER);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        note.setForeground(muted);
        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(note, BorderLayout.SOUTH);
        return card;
    }

    private void refreshDashboard() {
        if (totalValue == null || tableModel == null) return;
        int total = feedbackList.size();
        double service = 0, experience = 0, overall = 0;
        int[] counts = new int[6];
        for (Feedback f : feedbackList) {
            service += f.service;
            experience += f.experience;
            overall += f.overall;
            counts[f.overall]++;
        }
        totalValue.setText(String.valueOf(total));
        averageValue.setText(total == 0 ? "0.00" : format(overall / total));
        serviceValue.setText(total == 0 ? "0.00" : format(service / total));
        experienceValue.setText(total == 0 ? "0.00" : format(experience / total));
        satisfactionValue.setText(total == 0 ? "0.00" : format(overall / total));
        dashboardSubtitle.setText(total == 0 ? "No responses yet. Submit the first feedback to populate your insights."
                : total + (total == 1 ? " response collected so far." : " responses collected so far."));

        tableModel.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy  •  HH:mm");
        for (int i = feedbackList.size() - 1; i >= 0; i--) {
            Feedback f = feedbackList.get(i);
            tableModel.addRow(new Object[]{f.name, starsText(f.service), starsText(f.experience),
                    starsText(f.overall), f.comments.isEmpty() ? "—" : f.comments, f.created.format(dtf)});
        }
        if (chart != null) chart.setCounts(counts);
        filterTable();
    }

    private void filterTable() {
        if (feedbackTable == null || searchField == null) return;
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        for (int row = 0; row < feedbackTable.getRowCount(); row++) {
            boolean visible = false;
            for (int col : new int[]{0, 4}) {
                Object value = feedbackTable.getValueAt(row, col);
                if (value != null && value.toString().toLowerCase(Locale.ROOT).contains(query)) {
                    visible = true;
                    break;
                }
            }
            feedbackTable.setRowHeight(row, visible ? 32 : 0);
        }
    }

    private String format(double value) { return String.format(Locale.US, "%.2f", value); }
    private String starsText(int rating) { return rating + " / 5"; }

    // ------------------------------ CSV EXPORT ------------------------
    private void exportCsv() {
        if (feedbackList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no feedback records to export yet.",
                    "Nothing to export", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export feedback as CSV");
        chooser.setSelectedFile(new File("feedback_records.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".csv"))
            file = new File(file.getParentFile(), file.getName() + ".csv");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("Name,Service Quality,User Experience,Overall Satisfaction,Comments,Submitted At");
            writer.newLine();
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (Feedback f : feedbackList) {
                writer.write(csv(f.name) + "," + f.service + "," + f.experience + "," + f.overall
                        + "," + csv(f.comments) + "," + csv(f.created.format(dtf)));
                writer.newLine();
            }
            JOptionPane.showMessageDialog(this, "Your feedback records were exported successfully.",
                    "Export complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not export the file:\n" + ex.getMessage(),
                    "Export error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String csv(String value) {
        return "\"" + (value == null ? "" : value.replace("\"", "\"\"")) + "\"";
    }

    // ------------------------------ THEME SWITCH ----------------------
    private void toggleTheme() {
        // Preserve form entries while rebuilding the Swing components with the new palette.
        String savedName = nameField == null ? "" : nameField.getText();
        String savedComments = commentsArea == null ? "" : commentsArea.getText();
        int s = servicePicker == null ? 0 : servicePicker.getRating();
        int e = experiencePicker == null ? 0 : experiencePicker.getRating();
        int o = overallPicker == null ? 0 : overallPicker.getRating();
        darkMode = !darkMode;
        applyPalette();
        buildApplication();
        nameField.setText(savedName);
        commentsArea.setText(savedComments);
        servicePicker.setRating(s);
        experiencePicker.setRating(e);
        overallPicker.setRating(o);
        revalidate();
        repaint();
    }

    private void showToast(String message) {
        if (toastLabel == null) return;
        toastLabel.setText("✓   " + message);
        toastPanel.setVisible(true);
        root.revalidate();
        root.repaint();
        Timer timer = new Timer(3200, e -> {
            toastPanel.setVisible(false);
            root.revalidate();
        });
        timer.setRepeats(false);
        timer.start();
    }

    // ------------------------------ BUTTON STYLES ---------------------
    private JButton primaryButton(String label) {
        JButton button = new JButton(label);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(primary);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(primaryHover); }
            public void mouseExited(MouseEvent e) { button.setBackground(primary); }
        });
        return button;
    }

    private JButton secondaryButton(String label) {
        JButton button = new JButton(label);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(text);
        button.setBackground(surfaceAlt);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(border, 1, true));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(surface); }
            public void mouseExited(MouseEvent e) { button.setBackground(surfaceAlt); }
        });
        return button;
    }

    private void styleOutlineButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 10));
        button.setForeground(text);
        button.setBackground(surfaceAlt);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(border, 1, true));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        table.setForeground(text);
        table.setBackground(surface);
        table.setGridColor(border);
        table.setRowHeight(32);
        table.setSelectionBackground(darkMode ? new Color(48, 70, 102) : new Color(230, 240, 255));
        table.setSelectionForeground(text);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 9));
        header.setForeground(text);
        header.setBackground(surfaceAlt);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 35));
        header.setReorderingAllowed(false);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                if (!selected) comp.setBackground(row % 2 == 0 ? surface : surfaceAlt);
                comp.setForeground(text);
                setBorder(new EmptyBorder(0, 9, 0, 7));
                return comp;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++)
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
    }

    // ------------------------------ CUSTOM STAR PICKER ----------------
    private class StarPicker extends JPanel {
        private int rating = 0;
        private int hover = 0;
        private final JButton[] stars = new JButton[5];
        private final JLabel description = new JLabel("Not rated");
        private final String[] descriptions = {"Not rated", "Poor", "Fair", "Good", "Very good", "Excellent"};

        StarPicker() {
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.LEFT, 3, 0));
            for (int i = 1; i <= 5; i++) {
                final int value = i;
                JButton star = new JButton("★");
                stars[i - 1] = star;
                star.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 25));
                star.setForeground(new Color(197, 205, 218));
                star.setBackground(surface);
                star.setBorder(new EmptyBorder(0, 2, 0, 2));
                star.setFocusPainted(false);
                star.setContentAreaFilled(false);
                star.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                star.setToolTipText(value + " out of 5");
                star.addActionListener(e -> setRating(value));
                star.addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = value; updateStars(); }
                    public void mouseExited(MouseEvent e) { hover = 0; updateStars(); }
                });
                add(star);
            }
            description.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            description.setForeground(muted);
            description.setBorder(new EmptyBorder(0, 7, 0, 0));
            add(description);
            updateStars();
        }

        int getRating() { return rating; }
        void setRating(int value) { rating = Math.max(0, Math.min(5, value)); hover = 0; updateStars(); }

        private void updateStars() {
            int shown = hover > 0 ? hover : rating;
            for (int i = 0; i < 5; i++) {
                stars[i].setForeground(i < shown ? new Color(239, 177, 50) : new Color(177, 188, 204));
            }
            description.setText(descriptions[shown]);
            description.setForeground(shown == 0 ? muted : warning);
        }
    }

    // ------------------------------ CUSTOM CHART ----------------------
    private class RatingDistribution extends JPanel {
        private int[] counts = new int[6];
        RatingDistribution() { setOpaque(false); setPreferredSize(new Dimension(400, 170)); }
        void setCounts(int[] values) { counts = values.clone(); repaint(); }

        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int total = 0, max = 1;
            for (int i = 1; i <= 5; i++) { total += counts[i]; max = Math.max(max, counts[i]); }
            int left = 82;
            int right = Math.max(left + 70, getWidth() - 95);
            int width = right - left;
            int rowGap = Math.max(24, (getHeight() - 10) / 5);
            for (int rating = 5; rating >= 1; rating--) {
                int y = 5 + (5 - rating) * rowGap;
                g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g.setColor(text);
                g.drawString(rating + " star" + (rating == 1 ? "" : "s"), 8, y + 14);
                g.setColor(surfaceAlt);
                g.fillRoundRect(left, y + 2, width, 12, 12, 12);
                int filled = (int) (width * counts[rating] / (double) max);
                if (counts[rating] > 0) {
                    g.setPaint(new GradientPaint(left, y, primary, left + Math.max(8, filled), y, new Color(90, 157, 239)));
                    g.fillRoundRect(left, y + 2, Math.max(8, filled), 12, 12, 12);
                }
                g.setColor(muted);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String count = counts[rating] + (counts[rating] == 1 ? " response" : " responses");
                g.drawString(count, right + 9, y + 13);
            }
            if (total == 0) {
                g.setColor(muted);
                g.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                g.drawString("No feedback yet — submitted ratings will appear here.", left, getHeight() - 2);
            }
            g.dispose();
        }
    }

    // ------------------------------ ROUNDED SURFACE -------------------
    private static class SurfacePanel extends JPanel {
        private final int radius;
        private final Color fill;
        private final Color outline;
        SurfacePanel(int radius, Color fill, Color outline) {
            this.radius = radius; this.fill = fill; this.outline = outline;
            setOpaque(false);
        }
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fill);
            g.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g.setColor(outline);
            g.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    // ------------------------------ FEEDBACK MODEL --------------------
    private static class Feedback {
        final String name, comments;
        final int service, experience, overall;
        final LocalDateTime created;
        Feedback(String name, int service, int experience, int overall, String comments) {
            this.name = name; this.service = service; this.experience = experience;
            this.overall = overall; this.comments = comments; this.created = LocalDateTime.now();
        }
    }

    // ------------------------------ MAIN ------------------------------
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new FeedbackApplication().setVisible(true));
    }
}
