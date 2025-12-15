import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class DataStreams extends JFrame {

    // GUI Components
    private JTextArea originalTextArea;
    private JTextArea filteredTextArea;
    private JTextField searchField;

    // Currently loaded file
    private Path currentFile;

    public DataStreams() {
        setTitle("Java Data Stream Processing");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        createGUI();
    }

    private void createGUI() {

        // ===== TOP CONTROL PANEL =====
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton loadButton = new JButton("Load File");
        JButton searchButton = new JButton("Search");
        JButton quitButton = new JButton("Quit");

        searchField = new JTextField(20);

        controlPanel.add(loadButton);
        controlPanel.add(searchButton);
        controlPanel.add(new JLabel("Search String:"));
        controlPanel.add(searchField);
        controlPanel.add(quitButton);

        // ===== TEXT AREAS =====
        originalTextArea = new JTextArea();
        filteredTextArea = new JTextArea();

        originalTextArea.setEditable(false);
        filteredTextArea.setEditable(false);

        JScrollPane leftScrollPane = new JScrollPane(originalTextArea);
        JScrollPane rightScrollPane = new JScrollPane(filteredTextArea);

        leftScrollPane.setBorder(
                BorderFactory.createTitledBorder("Original File")
        );
        rightScrollPane.setBorder(
                BorderFactory.createTitledBorder("Filtered Results")
        );

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftScrollPane,
                rightScrollPane
        );
        splitPane.setDividerLocation(500);

        // ===== ADD TO FRAME =====
        add(controlPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        // ===== BUTTON ACTIONS =====
        loadButton.addActionListener(this::loadFile);
        searchButton.addActionListener(this::searchFile);
        quitButton.addActionListener(e -> System.exit(0));
    }

    // ================= FILE LOADING =================
    private void loadFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile().toPath();

            originalTextArea.setText("");
            filteredTextArea.setText("");

            try {
                List<String> lines = Files.readAllLines(currentFile);
                lines.forEach(line ->
                        originalTextArea.append(line + "\n")
                );
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Error loading file:\n" + ex.getMessage(),
                        "File Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // ================= STREAM SEARCH =================
    private void searchFile(ActionEvent e) {

        if (currentFile == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please load a file before searching.",
                    "No File Loaded",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String searchText = searchField.getText().trim();
        filteredTextArea.setText("");

        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a search string.",
                    "Empty Search",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // ===== REQUIRED STREAM + FILTER + LAMBDA =====
        try (Stream<String> lines = Files.lines(currentFile)) {

            lines
                    .filter(line -> line.contains(searchText))
                    .forEach(line ->
                            filteredTextArea.append(line + "\n")
                    );

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error processing file:\n" + ex.getMessage(),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new DataStreams().setVisible(true);
        });
    }
}
