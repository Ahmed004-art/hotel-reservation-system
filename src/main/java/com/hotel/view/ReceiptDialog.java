package com.hotel.view;

import com.hotel.model.Booking;
import com.hotel.ui.AnimatedButton;
import com.hotel.ui.LogoMark;
import com.hotel.ui.Palette;
import com.hotel.ui.RoundedPanel;
import com.hotel.ui.StatusPill;
import com.hotel.ui.StyledLabel;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.print.PrinterException;
import java.time.format.DateTimeFormatter;

/** Modal receipt for a booking, with a Print button (uses Swing's built-in printing). */
public class ReceiptDialog extends JDialog {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy");

    public ReceiptDialog(JFrame owner, Booking b) {
        super(owner, "Receipt - booking #" + b.getId(), true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        RoundedPanel paper = new RoundedPanel(new BorderLayout(0, 16));
        paper.setPadding(24, 28, 24, 28);

        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        head.add(new LogoMark(44), BorderLayout.WEST);
        JPanel headText = new JPanel(new GridLayout(2, 1));
        headText.setOpaque(false);
        headText.add(new StyledLabel("Serene Stay Hotel", StyledLabel.Style.HEADING));
        headText.add(new StyledLabel("Booking receipt #" + b.getId(), StyledLabel.Style.SMALL));
        head.add(headText, BorderLayout.CENTER);
        JPanel pillHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        pillHolder.setOpaque(false);
        pillHolder.add(new StatusPill(b.getStatus()));
        head.add(pillHolder, BorderLayout.EAST);

        JPanel lines = new JPanel(new GridLayout(0, 2, 8, 10));
        lines.setOpaque(false);
        addLine(lines, "Guest", b.getGuestName());
        addLine(lines, "Room", b.getRoomNumber() + " (" + b.getRoomType() + ")");
        addLine(lines, "Check-in", b.getCheckIn().format(DATE));
        addLine(lines, "Check-out", b.getCheckOut().format(DATE));
        addLine(lines, "Nights", String.valueOf(b.getNights()));
        addLine(lines, "Breakfast", b.isBreakfast() ? "Included" : "Not included");
        addLine(lines, "Payment", b.getPaymentMethod());

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setBorder(new EmptyBorder(8, 0, 0, 0));
        totalRow.add(new StyledLabel("TOTAL", StyledLabel.Style.HEADING), BorderLayout.WEST);
        totalRow.add(new StyledLabel(String.format("SLE %,.2f", b.getTotal()), StyledLabel.Style.TITLE,
                Palette.PRIMARY), BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(new JSeparator(), BorderLayout.NORTH);
        body.add(lines, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(new JSeparator(), BorderLayout.NORTH);
        bottom.add(totalRow, BorderLayout.CENTER);
        bottom.add(new StyledLabel("Thank you for staying with us!", StyledLabel.Style.MUTED), BorderLayout.SOUTH);
        body.add(bottom, BorderLayout.SOUTH);

        paper.add(head, BorderLayout.NORTH);
        paper.add(body, BorderLayout.CENTER);

        AnimatedButton print = new AnimatedButton("Print", "printer", AnimatedButton.Variant.PRIMARY);
        AnimatedButton close = new AnimatedButton("Close", AnimatedButton.Variant.GHOST);
        print.addActionListener(e -> print(paper));
        close.addActionListener(e -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(close);
        actions.add(print);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(14, 14, 18, 18));
        root.add(paper, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(print);
        getAccessibleContext().setAccessibleDescription("Receipt for booking " + b.getId()
                + String.format(", total %.2f Leones", b.getTotal()));

        setSize(520, 600);
        setLocationRelativeTo(owner);
    }

    private static void addLine(JPanel panel, String label, String value) {
        panel.add(new StyledLabel(label, StyledLabel.Style.MUTED));
        panel.add(new StyledLabel(value, StyledLabel.Style.STRONG));
    }

    /** Sends the receipt card to a printer (or "Microsoft Print to PDF"). */
    private void print(JPanel paper) {
        java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
        job.setJobName("Hotel receipt");
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) {
                return java.awt.print.Printable.NO_SUCH_PAGE;
            }
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) graphics;
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            double scale = Math.min(1.0, pageFormat.getImageableWidth() / paper.getWidth());
            g2.scale(scale, scale);
            paper.printAll(g2);
            return java.awt.print.Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Printing failed: " + ex.getMessage(),
                        "Print", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
