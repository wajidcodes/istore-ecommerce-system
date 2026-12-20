package cDashboard;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

/**
 * Standalone wishlist panel for the customer dashboard.
 *
 * Shows the product titles saved by one customer, with refresh and
 * remove-selected actions. All data access goes through
 * WishlistService; this panel contains no database code. It is not
 * wired into dashboard navigation yet.
 */
public class WishlistPanel extends JPanel {

    private static final String EMPTY_MESSAGE =
            "Your wishlist is empty. Save products you like and they will appear here.";

    private final String customerEmail;
    private final DefaultListModel<String> wishlistModel;
    private final JList<String> wishlistList;
    private final JLabel statusLabel;

    /**
     * Creates the wishlist panel for one customer.
     *
     * @param customerEmail email of the signed-in customer, as passed
     *                      to the other customer dashboard panels
     */
    public WishlistPanel(String customerEmail) {
        this.customerEmail = customerEmail == null ? "" : customerEmail.trim();
        this.wishlistModel = new DefaultListModel<>();
        this.wishlistList = new JList<>(wishlistModel);
        this.statusLabel = new JLabel(EMPTY_MESSAGE, SwingConstants.CENTER);
        initComponents();
        loadWishlist();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(980, 600));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("My Wishlist", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        wishlistList.setFont(new Font("Arial", Font.PLAIN, 16));
        wishlistList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(wishlistList);
        add(scrollPane, BorderLayout.CENTER);

        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.setFocusable(false);
        refreshButton.addActionListener(e -> loadWishlist());

        JButton removeButton = new JButton("Remove selected");
        removeButton.setFont(new Font("Arial", Font.BOLD, 14));
        removeButton.setFocusable(false);
        removeButton.addActionListener(e -> removeSelected());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(refreshButton);
        buttonPanel.add(removeButton);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(Color.WHITE);
        footerPanel.add(statusLabel, BorderLayout.NORTH);
        footerPanel.add(buttonPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    /** Reloads the saved product titles from WishlistService. */
    public void refreshWishlist() {
        loadWishlist();
    }

    private void loadWishlist() {
        wishlistModel.clear();

        if (customerEmail.isEmpty()) {
            statusLabel.setText("Please sign in to see your wishlist.");
            return;
        }

        List<String> productTitles = WishlistService.getWishlist(customerEmail);
        if (productTitles != null) {
            for (String productTitle : productTitles) {
                if (productTitle != null && !productTitle.trim().isEmpty()) {
                    wishlistModel.addElement(productTitle);
                }
            }
        }
        updateStatusForCurrentList();
    }

    private void removeSelected() {
        if (customerEmail.isEmpty()) {
            statusLabel.setText("Please sign in to see your wishlist.");
            return;
        }

        String selectedTitle = wishlistList.getSelectedValue();
        if (selectedTitle == null || selectedTitle.trim().isEmpty()) {
            statusLabel.setText("Select a product to remove from your wishlist.");
            return;
        }

        boolean removed = WishlistService.removeFromWishlist(customerEmail, selectedTitle);
        loadWishlist();

        if (!wishlistModel.isEmpty()) {
            if (removed) {
                statusLabel.setText("Removed \"" + selectedTitle + "\" from your wishlist.");
            } else {
                statusLabel.setText("Could not remove \"" + selectedTitle + "\" from your wishlist.");
            }
        }
    }

    private void updateStatusForCurrentList() {
        int count = wishlistModel.getSize();
        if (count == 0) {
            statusLabel.setText(EMPTY_MESSAGE);
        } else if (count == 1) {
            statusLabel.setText("You have 1 saved product in your wishlist.");
        } else {
            statusLabel.setText("You have " + count + " saved products in your wishlist.");
        }
    }
}
