package TypingSpeedtest;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;

@SuppressWarnings("serial")
public class MyFrame extends Frame implements ActionListener, Runnable {

    Label headingLabel, timerLabel, resultLabel;
    TextField inputField;
    Button startButton, submitButton;
    Canvas canvas;

    String testSentence = "";
    java.util.List<String> sentenceList = new ArrayList<>();
    long startTime, endTime;
    boolean isTimerRunning = false;
    int timerCount = 0;
    Thread timerThread;

    public MyFrame() {
        super("Typing Speed Test App");

        // Load sentences (from URL or fallback to defaults)
        sentenceList = loadSentencesFromURL(
                "https://raw.githubusercontent.com/tidyverse/stringr/main/data-raw/harvard-sentences.txt");

        headingLabel = new Label("Typing Speed Test");
        timerLabel = new Label("Timer: 0 sec");
        resultLabel = new Label("Result will be shown here.");
        inputField = new TextField();

        startButton = new Button("Start");
        submitButton = new Button("Submit");

        canvas = new Canvas() {
            public void paint(Graphics g) {
                drawComparison(g);
            }
        };

        setLayout(null);

        // UI positions
        headingLabel.setBounds(160, 40, 200, 30);
        timerLabel.setBounds(50, 80, 150, 30);
        canvas.setBounds(50, 120, 700, 70);
        inputField.setBounds(50, 200, 700, 30);
        startButton.setBounds(200, 250, 80, 30);
        submitButton.setBounds(400, 250, 80, 30);
        resultLabel.setBounds(50, 300, 700, 30);

        // Initial settings
        canvas.setBackground(Color.white);
        inputField.setEnabled(false);

        // Add components
        add(headingLabel);
        add(timerLabel);
        add(canvas);
        add(inputField);
        add(startButton);
        add(submitButton);
        add(resultLabel);

        // Add listeners
        startButton.addActionListener(this);
        submitButton.addActionListener(this);
        inputField.addTextListener(e -> canvas.repaint());

        // Close app
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                isTimerRunning = false;
                dispose();
            }
        });
    }

    // Button actions
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startButton) {
            inputField.setText("");
            resultLabel.setText("Result will be shown here.");
            timerLabel.setText("Timer: 0 sec");

            int index = new Random().nextInt(sentenceList.size());
            testSentence = sentenceList.get(index);

            startTime = System.currentTimeMillis();
            inputField.setEnabled(true);
            inputField.requestFocus();

            isTimerRunning = true;
            timerCount = 0;
            timerThread = new Thread(this);
            timerThread.start();

            canvas.repaint();
        }

        if (e.getSource() == submitButton) {
            endTime = System.currentTimeMillis();
            isTimerRunning = false;

            String typedText = inputField.getText().trim();
            double timeTaken = (endTime - startTime) / 1000.0;

            int wordCount = typedText.isEmpty() ? 0 : typedText.split("\\s+").length;
            double wpm = (wordCount / timeTaken) * 60;

            int correctChars = 0;
            int minLen = Math.min(testSentence.length(), typedText.length());
            for (int i = 0; i < minLen; i++) {
                if (testSentence.charAt(i) == typedText.charAt(i)) {
                    correctChars++;
                }
            }
            double accuracy = ((double) correctChars / testSentence.length()) * 100;

            timerLabel.setText("Timer: " + String.format("%.0f", timeTaken) + " sec");
            resultLabel.setText(String.format("WPM: %.2f | Accuracy: %.2f%%", wpm, accuracy));
        }
    }

    // Timer
    public void run() {
        while (isTimerRunning) {
            long elapsed = (System.currentTimeMillis() - startTime) / 1000;
            timerLabel.setText("Timer: " + elapsed + " sec");

            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                // ignored
            }
        }
    }

    // Draw colored comparison
    void drawComparison(Graphics g) {
        g.setFont(new Font("Courier New", Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        int charWidth = fm.charWidth('W');
        int charHeight = fm.getHeight();

        int x = 10;
        int y = 30;
        int maxWidth = canvas.getWidth() - 20;

        String typed = inputField.getText();

        for (int i = 0; i < testSentence.length(); i++) {
            if (x + charWidth > maxWidth) {
                x = 10;
                y += charHeight + 5;
            }

            char expected = testSentence.charAt(i);
            if (i < typed.length()) {
                char typedChar = typed.charAt(i);

                if (expected == typedChar) {
                    g.setColor(Color.GREEN);
                } else if (expected == ' ' && typedChar != ' ') {
                    g.setColor(Color.BLACK);
                } else {
                    g.setColor(Color.RED);
                }
            } else {
                g.setColor(Color.BLACK);
            }

            g.drawString(String.valueOf(expected), x, y);
            x += charWidth;
        }
    }

    // === Sentence Loader (merged here) ===
    public static List<String> loadSentencesFromURL(String urlString) {
        List<String> sentenceList = new ArrayList<>();
        try {
            URL url = new URL(urlString);
            BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream()));
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    sentenceList.add(line.trim());
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error loading from URL: " + e.getMessage());
        }

        if (sentenceList.isEmpty()) {
            // fallback default sentences
            sentenceList.add("Default sentence: Could not load from URL.");
            sentenceList.add("The quick brown fox jumps over the lazy dog.");
            sentenceList.add("Java programming is fun.");
        }

        return sentenceList;
    }
}

// Main class
class TypingSpeedTest {
    public static void main(String[] args) {
        MyFrame f = new MyFrame();
        f.setSize(800, 400);
        f.setVisible(true);
    }
}
