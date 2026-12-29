package cDashboard;

import javax.swing.JPanel;

/**
 * Cart view shown from the customer dashboard.
 *
 * C_Dashboard creates this class with the signed-in customer's email
 * and adds myCartsPanel to the dashboard frame. The actual cart UI
 * and its database loading live in CartPanel, which builds itself
 * and loads the cart items in its constructor.
 */
public class MyCarts {

    public JPanel myCartsPanel;

    private final CartPanel cartPanel;

    public MyCarts(String email, C_Dashboard dashboard) {
        cartPanel = new CartPanel(email, dashboard);
        myCartsPanel = cartPanel;
    }
}
