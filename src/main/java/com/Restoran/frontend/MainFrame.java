package com.Restoran.frontend;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.MatteBorder;

import com.Restoran.backend.Controller.DashboardController;
import com.Restoran.backend.Controller.MejaController;
import com.Restoran.backend.Controller.PelangganController;
import com.Restoran.backend.Controller.ReservasiController;
import com.Restoran.backend.Repository.DashboardRepository;
import com.Restoran.backend.Repository.MejaRepository;
import com.Restoran.backend.Repository.PelangganRepository;
import com.Restoran.backend.Repository.ReservasiRepository;
import com.Restoran.backend.Service.DashboardService;
import com.Restoran.backend.Service.MejaService;
import com.Restoran.backend.Service.PelangganService;
import com.Restoran.backend.Service.ReservasiServiceImpl;
import com.Restoran.frontend.Panel.DashboardPanel;
import com.Restoran.frontend.Panel.MejaPanel;
import com.Restoran.frontend.Panel.PelangganPanel;
import com.Restoran.frontend.Panel.ReservasiPanel;

public class MainFrame extends JFrame {
    private static final Color NAVY = new Color(27, 42, 65);
    private static final Color NAVY_HOVER = new Color(38, 56, 84);
    private static final Color BLUE = new Color(40, 105, 180);
    private static final Color MUTED = new Color(205, 216, 230);
    private static final Color ACCENT = new Color(122, 178, 240);

    private final JPanel cards = new JPanel(new CardLayout());
    private final JPanel navPanel = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, Runnable> refreshActions = new LinkedHashMap<>();
    private String activeMenu;

    public MainFrame() {
        super("RestoReserve - Sistem Reservasi Restoran");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        MejaController mejaController = new MejaController(new MejaService(new MejaRepository()));
        PelangganController pelangganController = new PelangganController(
                new PelangganService(new PelangganRepository()));
        DashboardController dashboardController = new DashboardController(
                new DashboardService(new DashboardRepository()));
        ReservasiController reservasiController = new ReservasiController(
                new ReservasiServiceImpl(new ReservasiRepository(),
                        new MejaRepository(), new PelangganRepository()));

        DashboardPanel dashboardPanel = new DashboardPanel(dashboardController);
        ReservasiPanel reservasiPanel = new ReservasiPanel(reservasiController);
        PelangganPanel pelangganPanel = new PelangganPanel(pelangganController);
        MejaPanel mejaPanel = new MejaPanel(mejaController);

        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setOpaque(false);

        addMenu("dashboard", "Dashboard", dashboardPanel, dashboardPanel::muatData);
        addMenu("reservasi", "Reservasi", reservasiPanel, reservasiPanel::refreshData);
        addMenu("pelanggan", "Pelanggan", pelangganPanel, pelangganPanel::muatData);
        addMenu("meja", "Meja", mejaPanel, mejaPanel::refreshData);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(buildSidebar(), BorderLayout.WEST);
        getContentPane().add(cards, BorderLayout.CENTER);

        showCard("dashboard");
    }

    private void addMenu(String key, String label, JPanel panel, Runnable refresh) {
        cards.add(panel, key);
        navPanel.add(navButton(key, label));
        if (refresh != null) {
            refreshActions.put(key, refresh);
        }
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(220, 0));

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(24, 22, 28, 22));

        JLabel title = new JLabel("RESTORESERVE");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 19f));
        JLabel subtitle = new JLabel("Reservation Management");
        subtitle.setForeground(MUTED);
        subtitle.setFont(subtitle.getFont().deriveFont(11f));

        brand.add(title);
        brand.add(Box.createVerticalStrut(4));
        brand.add(subtitle);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navPanel, BorderLayout.CENTER);
        return sidebar;
    }

    private JButton navButton(String key, String label) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13f));
        button.setForeground(MUTED);
        button.setBackground(NAVY);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(navBorder(false));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(0f);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> showCard(key));
        button.getModel().addChangeListener(e -> {
            if (!key.equals(activeMenu)) {
                button.setBackground(button.getModel().isRollover() ? NAVY_HOVER : NAVY);
            }
        });
        navButtons.put(key, button);
        return button;
    }

    private void showCard(String key) {
        activeMenu = key;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            JButton button = entry.getValue();
            button.setBackground(active ? BLUE : NAVY);
            button.setForeground(active ? Color.WHITE : MUTED);
            button.setBorder(navBorder(active));
        }
        ((CardLayout) cards.getLayout()).show(cards, key);
        Runnable refresh = refreshActions.get(key);
        if (refresh != null) {
            refresh.run();
        }
    }

    private static Border navBorder(boolean active) {
        return BorderFactory.createCompoundBorder(
                new MatteBorder(0, 4, 0, 0, active ? ACCENT : NAVY),
                BorderFactory.createEmptyBorder(11, 18, 11, 16)
        );
    }
}