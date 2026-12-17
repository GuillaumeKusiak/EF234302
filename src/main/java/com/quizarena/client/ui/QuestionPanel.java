package com.quizarena.client.ui;

import com.quizarena.common.Question;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

public class QuestionPanel extends JPanel {

    public interface AnswerAction {
        void answer(int questionNumber, int choice);
    }

    private final JLabel progress = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private final JLabel timerLabel = Theme.label(" ", Theme.HEADING, Theme.ACCENT);
    private final JLabel questionText = Theme.label(" ", Theme.HEADING, Theme.TEXT);
    private final JLabel status = Theme.label(" ", Theme.BODY, Theme.MUTED);
    private final JButton[] answerButtons = new JButton[Question.CHOICE_COUNT];
    private final DefaultListModel<String> scoreboard = new DefaultListModel<>();
    private final Timer countdown;

    private int questionNumber;
    private int secondsLeft;
    private int selected = -1;

    public QuestionPanel(AnswerAction action) {
        super(new BorderLayout(16, 16));
        Theme.panel(this);

        countdown = new Timer(1000, e -> tick());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(progress, BorderLayout.WEST);
        top.add(timerLabel, BorderLayout.EAST);
        top.add(questionText, BorderLayout.SOUTH);
        questionText.setPreferredSize(new Dimension(500, 90));

        JPanel answers = new JPanel(new GridLayout(2, 2, 12, 12));
        answers.setOpaque(false);
        for (int i = 0; i < answerButtons.length; i++) {
            int choice = i;
            answerButtons[i] = Theme.button(" ", Theme.ANSWER_COLORS[i]);
            answerButtons[i].addActionListener(e -> choose(choice, action));
            answers.add(answerButtons[i]);
        }

        JPanel side = new JPanel(new BorderLayout(0, 8));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(190, 0));
        side.add(Theme.label("Scoreboard", Theme.BODY, Theme.MUTED), BorderLayout.NORTH);
        side.add(Theme.list(scoreboard), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(answers, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);
    }

    public void showQuestion(int number, int total, int seconds, String text, List<String> choices) {
        questionNumber = number;
        selected = -1;
        progress.setText("Question " + number + " / " + total);
        questionText.setText("<html><div style='text-align:center;width:420px'>" + escape(text) + "</div></html>");
        for (int i = 0; i < answerButtons.length; i++) {
            answerButtons[i].setText("<html><center>" + escape(choices.get(i)) + "</center></html>");
            answerButtons[i].setBackground(Theme.ANSWER_COLORS[i]);
            answerButtons[i].setEnabled(true);
        }
        status.setForeground(Theme.MUTED);
        status.setText("Pick your answer!");
        secondsLeft = seconds;
        timerLabel.setText(secondsLeft + " s");
        countdown.restart();
    }

    public void reveal(int correct) {
        countdown.stop();
        timerLabel.setText("0 s");
        for (int i = 0; i < answerButtons.length; i++) {
            answerButtons[i].setEnabled(false);
            answerButtons[i].setBackground(i == correct ? Theme.SUCCESS : Theme.SURFACE);
        }
        if (selected == correct) {
            showMessage("Correct! +1 point", false);
            status.setForeground(Theme.SUCCESS);
        } else {
            showMessage(selected < 0 ? "Time is up!" : "Wrong answer.", true);
        }
    }

    public void setScores(Map<String, Integer> scores, String me) {
        scoreboard.clear();
        int rank = 1;
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            String suffix = entry.getKey().equals(me) ? "  (you)" : "";
            scoreboard.addElement(rank++ + ". " + entry.getKey() + " - " + entry.getValue() + suffix);
        }
    }

    public void showMessage(String message, boolean error) {
        status.setForeground(error ? Theme.DANGER : Theme.MUTED);
        status.setText(message);
    }

    public void stop() {
        countdown.stop();
    }

    private void choose(int choice, AnswerAction action) {
        if (selected >= 0) {
            return;
        }
        selected = choice;
        for (int i = 0; i < answerButtons.length; i++) {
            answerButtons[i].setEnabled(false);
            if (i != choice) {
                answerButtons[i].setBackground(Theme.SURFACE);
            }
        }
        showMessage("Answer sent. Waiting for the other players...", false);
        action.answer(questionNumber, choice);
    }

    private void tick() {
        secondsLeft = Math.max(0, secondsLeft - 1);
        timerLabel.setText(secondsLeft + " s");
        if (secondsLeft == 0) {
            countdown.stop();
        }
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
