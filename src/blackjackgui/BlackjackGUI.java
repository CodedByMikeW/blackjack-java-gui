package blackjackgui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;



public class BlackjackGUI extends JFrame {
    private Deck deck;
    private ArrayList<Card> playerHand;
    private ArrayList<Card> dealerHand;
    private boolean isGameOver;

    // GUI Components
    private JPanel dealerPanel, playerPanel, buttonPanel;
    private JLabel dealerLabel, playerLabel, statusLabel;
    private JButton hitButton, standButton, resetButton;

    public BlackjackGUI() {
        setTitle("Blackjack");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Create UI panels
        dealerPanel = new JPanel();
        playerPanel = new JPanel();
        buttonPanel = new JPanel();
       
        dealerPanel.setBackground(new Color(0, 128, 0)); // Casino green
        playerPanel.setBackground(new Color(0, 128, 0));
        buttonPanel.setBackground(Color.LIGHT_GRAY);

        // Labels
        dealerLabel = new JLabel("Dealer's Hand: ");
        dealerLabel.setForeground(Color.WHITE);
        dealerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        dealerPanel.add(dealerLabel);

        playerLabel = new JLabel("Your Hand: ");
        playerLabel.setForeground(Color.WHITE);
        playerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        playerPanel.add(playerLabel);

        statusLabel = new JLabel("Welcome to Blackjack! Press Reset to Start.", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));

        // Buttons
        hitButton = new JButton("Hit");
        standButton = new JButton("Stand");
        resetButton = new JButton("New Game");

        buttonPanel.add(hitButton);
        buttonPanel.add(standButton);
        buttonPanel.add(resetButton);

        // Main layout Assembly
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        centerPanel.add(dealerPanel);
        centerPanel.add(playerPanel);

        add(centerPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        hitButton.addActionListener(e -> playerHit());
        standButton.addActionListener(e -> dealerTurn());
        resetButton.addActionListener(e -> startNewGame());

        // Initialize state
        startNewGame();
    }

    private void startNewGame() {
        deck = new Deck();
        playerHand = new ArrayList<>();
        dealerHand = new ArrayList<>();
        isGameOver = false;

        // Deal initial cards
        playerHand.add(deck.drawCard());
        dealerHand.add(deck.drawCard());
        playerHand.add(deck.drawCard());
        dealerHand.add(deck.drawCard());

        hitButton.setEnabled(true);
        standButton.setEnabled(true);
        statusLabel.setText("Your turn. Hit or Stand?");
       
        updateDisplay(false);
    }

    private void playerHit() {
        if (!isGameOver) {
            playerHand.add(deck.drawCard());
            if (calculateHandValue(playerHand) > 21) {
                statusLabel.setText("You Busted! Dealer wins.");
                endGame();
            } else {
                updateDisplay(false);
            }
        }
    }

    private void dealerTurn() {
        if (isGameOver) return;

        int dealerValue = calculateHandValue(dealerHand);
        // Soft 17 rule: Dealer hits on anything less than 17
        while (dealerValue < 17) {
            dealerHand.add(deck.drawCard());
            dealerValue = calculateHandValue(dealerHand);
        }

        int playerValue = calculateHandValue(playerHand);

        if (dealerValue > 21) {
            statusLabel.setText("Dealer Busted! You win!");
        } else if (dealerValue > playerValue) {
            statusLabel.setText("Dealer wins (" + dealerValue + " to " + playerValue + ").");
        } else if (playerValue > dealerValue) {
            statusLabel.setText("You win (" + playerValue + " to " + dealerValue + ")!");
        } else {
            statusLabel.setText("It's a Tie (Push)!");
        }

        endGame();
    }

    private void endGame() {
        isGameOver = true;
        hitButton.setEnabled(false);
        standButton.setEnabled(false);
        updateDisplay(true); // Reveal dealer's hidden card
    }

    // Smart calculation logic that dynamically reduces Ace value from 11 to 1 if necessary
    private int calculateHandValue(ArrayList<Card> hand) {
        int value = 0;
        int aceCount = 0;

        for (Card card : hand) {
            value += card.getValue();
            if (card.getRank().equals("A")) {
                aceCount++;
            }
        }

        while (value > 21 && aceCount > 0) {
            value -= 10;
            aceCount--;
        }

        return value;
    }

    private void updateDisplay(boolean revealDealer) {
        // Update Player Display
        StringBuilder sbPlayer = new StringBuilder("Your Hand: ");
        for (Card card : playerHand) {
            sbPlayer.append("[").append(card.toString()).append("] ");
        }
        sbPlayer.append(" | Total: ").append(calculateHandValue(playerHand));
        playerLabel.setText(sbPlayer.toString());

        // Update Dealer Display
        StringBuilder sbDealer = new StringBuilder("Dealer's Hand: ");
        if (revealDealer) {
            for (Card card : dealerHand) {
                sbDealer.append("[").append(card.toString()).append("] ");
            }
            sbDealer.append(" | Total: ").append(calculateHandValue(dealerHand));
        } else {
            // Hide the dealer's first card, typical casino style
            sbDealer.append("[Hidden Card] ").append("[").append(dealerHand.get(1).toString()).append("]");
        }
        dealerLabel.setText(sbDealer.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BlackjackGUI().setVisible(true);
        });
    }
}
