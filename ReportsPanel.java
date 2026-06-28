package org;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class ReportsPanel extends JPanel {

    private JLabel lblTotalRevenue, lblTotalInvoices, lblAvgBill;
    private ArrayList<String> dates = new ArrayList<>();
    private ArrayList<Double> revenues = new ArrayList<>();

    public ReportsPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        Color primaryColor = new Color(46, 65, 86);

        JLabel lblTitle = new JLabel("REPORTS & BUSINESS ANALYTICS", JLabel.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(primaryColor);
        add(lblTitle, BorderLayout.NORTH);


        JPanel pnlCards = new JPanel(new GridLayout(1, 3, 20, 0));
        pnlCards.setBackground(new Color(245, 246, 250));

        lblTotalRevenue = createAnalyticsCard(pnlCards, "TOTAL REVENUE", "Rs. 0.00", new Color(46, 204, 113));
        lblTotalInvoices = createAnalyticsCard(pnlCards, "TOTAL INVOICES GENERATED", "0", new Color(52, 152, 219));
        lblAvgBill = createAnalyticsCard(pnlCards, "AVERAGE TICKET SIZE", "Rs. 0.00", new Color(155, 89, 182));

        add(pnlCards, BorderLayout.CENTER);


        JPanel pnlChartHolder = new JPanel(new BorderLayout());
        pnlChartHolder.setBackground(Color.WHITE);
        pnlChartHolder.setBorder(new LineBorder(new Color(220, 224, 230), 1, true));
        pnlChartHolder.setPreferredSize(new Dimension(800, 350));

        JLabel lblChartTitle = new JLabel("  Daily Revenue Breakdown (Last 5 Days Status)", JLabel.LEFT);
        lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblChartTitle.setForeground(primaryColor);
        lblChartTitle.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        pnlChartHolder.add(lblChartTitle, BorderLayout.NORTH);


        JPanel pnlBarChart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();
                int padding = 50;


                g2.setColor(new Color(200, 200, 200));
                g2.drawLine(padding, height - padding, width - padding, height - padding); // X Axis

                if (revenues.isEmpty()) {
                    g2.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                    g2.drawString("No sufficient invoice data found to plot charts.", width / 3, height / 2);
                    return;
                }


                double maxRevenue = 0;
                for (double rev : revenues) {
                    if (rev > maxRevenue) maxRevenue = rev;
                }
                if (maxRevenue == 0) maxRevenue = 1.0;

                int barWidth = (width - 2 * padding) / (revenues.size() * 2);
                int xSection = (width - 2 * padding) / revenues.size();


                for (int i = 0; i < revenues.size(); i++) {
                    int x = padding + (i * xSection) + (barWidth / 2);
                    double value = revenues.get(i);
                    int barHeight = (int) ((value / maxRevenue) * (height - 2 * padding));
                    int y = height - padding - barHeight;


                    g2.setColor(new Color(52, 152, 219));
                    g2.fillRect(x, y, barWidth, barHeight);


                    g2.setColor(new Color(41, 128, 185));
                    g2.drawRect(x, y, barWidth, barHeight);


                    g2.setColor(Color.DARK_GRAY);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    g2.drawString("Rs." + (int)value, x - 5, y - 8);


                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                    g2.drawString(dates.get(i), x - 10, height - padding + 20);
                }
            }
        };
        pnlBarChart.setBackground(Color.WHITE);
        pnlChartHolder.add(pnlBarChart, BorderLayout.CENTER);

        add(pnlChartHolder, BorderLayout.SOUTH);


        loadAnalyticsData();
    }

    private JLabel createAnalyticsCard(JPanel parent, String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(new Color(220, 224, 230), 1, true));


        JPanel stripe = new JPanel();
        stripe.setBackground(accentColor);
        stripe.setPreferredSize(new Dimension(6, 0));
        card.add(stripe, BorderLayout.WEST);

        JPanel pnlText = new JPanel(new GridLayout(2, 1, 5, 5));
        pnlText.setBackground(Color.WHITE);
        pnlText.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(new Color(127, 140, 141));
        pnlText.add(lblTitle);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValue.setForeground(new Color(44, 62, 80));
        pnlText.add(lblValue);

        card.add(pnlText, BorderLayout.CENTER);
        parent.add(card);

        return lblValue;
    }

    private void loadAnalyticsData() {
        try {
            Connection conn = DBConnection.getInstance().getConnection();


            String summaryQuery = "SELECT SUM(CAST(total_amount AS DECIMAL(10,2))) as total_rev, " +
                    "COUNT(invoice_id) as total_inv, " +
                    "AVG(CAST(total_amount AS DECIMAL(10,2))) as avg_rev FROM invoices";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(summaryQuery);
            if (rs.next()) {
                double totalRev = rs.getDouble("total_rev");
                int totalInv = rs.getInt("total_inv");
                double avgRev = rs.getDouble("avg_rev");

                lblTotalRevenue.setText(String.format("Rs. %.2f", totalRev));
                lblTotalInvoices.setText(String.valueOf(totalInv));
                lblAvgBill.setText(String.format("Rs. %.2f", avgRev));
            }


            String chartQuery = "SELECT date, SUM(CAST(total_amount AS DECIMAL(10,2))) as daily_total " +
                    "FROM invoices GROUP BY date ORDER BY date DESC LIMIT 5";
            ResultSet rsChart = conn.createStatement().executeQuery(chartQuery);

            dates.clear();
            revenues.clear();
            while (rsChart.next()) {

                dates.add(rsChart.getString("date"));
                revenues.add(rsChart.getDouble("daily_total"));
            }

            repaint();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}