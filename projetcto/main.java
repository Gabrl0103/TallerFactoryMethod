import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

// --- PRODUCT INTERFACE ---
interface Invoice {
    String getCountryName();
    String getRegulationDetails();
    double calculateTax(double amount);
    String getCurrencySymbol();
}

// --- CONCRETE PRODUCTS ---
class ColombiaInvoice implements Invoice {
    @Override
    public String getCountryName() { return "Colombia"; }
    @Override
    public String getRegulationDetails() { return "IVA 19% - Estatuto Tributario (DIAN)"; }
    @Override
    public double calculateTax(double amount) { return amount * 0.19; }
    @Override
    public String getCurrencySymbol() { return "COP"; }
}

class MexicoInvoice implements Invoice {
    @Override
    public String getCountryName() { return "México"; }
    @Override
    public String getRegulationDetails() { return "IVA 16% - Ley del IVA (SAT)"; }
    @Override
    public double calculateTax(double amount) { return amount * 0.16; }
    @Override
    public String getCurrencySymbol() { return "MXN"; }
}

class EcuadorInvoice implements Invoice {
    @Override
    public String getCountryName() { return "Ecuador"; }
    @Override
    public String getRegulationDetails() { return "IVA 15% - Ley de Régimen Tributario (SRI)"; }
    @Override
    public double calculateTax(double amount) { return amount * 0.15; }
    @Override
    public String getCurrencySymbol() { return "USD"; }
}

class PeruInvoice implements Invoice {
    @Override
    public String getCountryName() { return "Perú"; }
    @Override
    public String getRegulationDetails() { return "IGV 18% - Ley de Comprobantes (SUNAT)"; }
    @Override
    public double calculateTax(double amount) { return amount * 0.18; }
    @Override
    public String getCurrencySymbol() { return "PEN"; }
}

// --- CREATOR (ABSTRACT CLASS) ---
abstract class InvoiceFactory {
    public abstract Invoice createInvoice();

    public String generateInvoiceReport(double amount) {
        Invoice invoice = createInvoice();
        double tax = invoice.calculateTax(amount);
        double total = amount + tax;
        DecimalFormat df = new DecimalFormat("#,###.00");

        return "DETALLES DE FACTURACIÓN\n" +
               "==============================\n" +
               "País: " + invoice.getCountryName() + "\n" +
               "Regulación: " + invoice.getRegulationDetails() + "\n" +
               "Subtotal: " + invoice.getCurrencySymbol() + " " + df.format(amount) + "\n" +
               "Impuestos: " + invoice.getCurrencySymbol() + " " + df.format(tax) + "\n" +
               "Total: " + invoice.getCurrencySymbol() + " " + df.format(total);
    }
}

// --- CONCRETE CREATORS ---
class ColombiaFactory extends InvoiceFactory {
    @Override public Invoice createInvoice() { return new ColombiaInvoice(); }
}

class MexicoFactory extends InvoiceFactory {
    @Override public Invoice createInvoice() { return new MexicoInvoice(); }
}

class EcuadorFactory extends InvoiceFactory {
    @Override public Invoice createInvoice() { return new EcuadorInvoice(); }
}

class PeruFactory extends InvoiceFactory {
    @Override public Invoice createInvoice() { return new PeruInvoice(); }
}

// --- USER INTERFACE AND MAIN ---
public class Main extends JFrame {
    private JComboBox<String> countrySelector;
    private JTextField amountField;
    private JTextArea outputArea;

    public Main() {
        setupWindow();
        initializeComponents();
    }

    private void setupWindow() {
        setTitle("Sistema de Facturación Internacional");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
    }

    private void initializeComponents() {
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        countrySelector = new JComboBox<>(new String[]{"Colombia", "México", "Ecuador", "Perú"});
        amountField = new JTextField();
        JButton processButton = new JButton("Generar Factura");

        inputPanel.add(new JLabel("Seleccione el País:"));
        inputPanel.add(countrySelector);
        inputPanel.add(new JLabel("Monto Base:"));
        inputPanel.add(amountField);
        inputPanel.add(new JLabel("Acción:"));
        inputPanel.add(processButton);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setBackground(new Color(245, 245, 245));

        processButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                processInvoice();
            }
        });

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);
    }

    private void processInvoice() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            InvoiceFactory factory;

            switch (countrySelector.getSelectedIndex()) {
                case 0: factory = new ColombiaFactory(); break;
                case 1: factory = new MexicoFactory(); break;
                case 2: factory = new EcuadorFactory(); break;
                case 3: factory = new PeruFactory(); break;
                default: return;
            }

            outputArea.setText(factory.generateInvoiceReport(amount));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, ingrese un monto numérico válido.");
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}