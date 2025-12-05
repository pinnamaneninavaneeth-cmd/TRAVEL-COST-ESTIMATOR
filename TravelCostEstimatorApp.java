import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

public class TravelCostEstimatorApp extends JFrame {

    private JTextField distanceField, fuelPriceField, customEfficiencyField;
    private JCheckBox roundTripBox;
    private JComboBox<String> vehicleCombo;
    private JSpinner travelersSpinner, daysSpinner;
    private JTextField accommodationField, foodPerDayField;
    private JTextField tollsField, parkingField, sightseeingField, miscField;
    private JTextArea outputArea;
    private JButton calculateButton, resetButton, exportButton;

    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    public TravelCostEstimatorApp() {
        super("Interactive Travel Cost Estimator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(buildInputPanel(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout(6, 6));
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        right.add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        calculateButton = new JButton("Calculate");
        resetButton = new JButton("Reset");
        exportButton = new JButton("Export CSV");
        bottom.add(resetButton);
        bottom.add(exportButton);
        bottom.add(calculateButton);
        right.add(bottom, BorderLayout.SOUTH);

        add(right, BorderLayout.CENTER);

        attachActions();

        outputArea.setText("Welcome! Fill details and click Calculate.\nHappy travels 😊\n");
    }

    private JPanel buildInputPanel() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(420, 0));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Trip Inputs"));

        JPanel t = new JPanel(new GridLayout(0,2,6,6));
        t.setBorder(BorderFactory.createTitledBorder("Travel Details"));

        distanceField = new JTextField("200");
        t.add(new JLabel("Distance (km):")); t.add(distanceField);

        roundTripBox = new JCheckBox("Yes", true);
        t.add(new JLabel("Round Trip:")); t.add(roundTripBox);

        vehicleCombo = new JComboBox<>(new String[]{
                "Car - Petrol (15 km/l)","Car - Diesel (18 km/l)",
                "Bike (45 km/l)","Minivan (12 km/l)",
                "Custom (enter eff.)"
        });
        t.add(new JLabel("Vehicle Type:")); t.add(vehicleCombo);

        customEfficiencyField = new JTextField("15");
        customEfficiencyField.setEditable(false);
        t.add(new JLabel("Custom Efficiency:")); t.add(customEfficiencyField);

        fuelPriceField = new JTextField("95");
        t.add(new JLabel("Fuel Price/Litre:")); t.add(fuelPriceField);

        p.add(t);

        JPanel stay = new JPanel(new GridLayout(0,2,6,6));
        stay.setBorder(BorderFactory.createTitledBorder("Stay & Food"));

        travelersSpinner = new JSpinner(new SpinnerNumberModel(2,1,200,1));
        stay.add(new JLabel("Travellers:")); stay.add(travelersSpinner);

        daysSpinner = new JSpinner(new SpinnerNumberModel(2,1,365,1));
        stay.add(new JLabel("Days:")); stay.add(daysSpinner);

        accommodationField = new JTextField("3000");
        stay.add(new JLabel("Stay/Night:")); stay.add(accommodationField);

        foodPerDayField = new JTextField("300");
        stay.add(new JLabel("Food/Day/Person:")); stay.add(foodPerDayField);

        p.add(stay);

        JPanel extra = new JPanel(new GridLayout(0,2,6,6));
        extra.setBorder(BorderFactory.createTitledBorder("Extras"));

        tollsField = new JTextField("200"); extra.add(new JLabel("Tolls:")); extra.add(tollsField);
        parkingField = new JTextField("100"); extra.add(new JLabel("Parking:")); extra.add(parkingField);
        sightseeingField = new JTextField("500"); extra.add(new JLabel("Sightseeing:")); extra.add(sightseeingField);
        miscField = new JTextField("300"); extra.add(new JLabel("Misc:")); extra.add(miscField);

        p.add(extra);
        return p;
    }

    private void attachActions() {
        vehicleCombo.addActionListener(e -> {
            String s = String.valueOf(vehicleCombo.getSelectedItem());
            customEfficiencyField.setEditable(s.startsWith("Custom"));
            if(!s.startsWith("Custom")){
                if(s.contains("Petrol")) customEfficiencyField.setText("15");
                if(s.contains("Diesel")) customEfficiencyField.setText("18");
                if(s.contains("Bike")) customEfficiencyField.setText("45");
                if(s.contains("Minivan")) customEfficiencyField.setText("12");
            }
        });

        calculateButton.addActionListener(e -> calculateAndDisplay());
        resetButton.addActionListener(e -> resetAll());
        exportButton.addActionListener(e -> exportCSV());
    }

    private void calculateAndDisplay() {
        try {
            double dist = parsePositive(distanceField.getText(),"Distance");
            double eff = parsePositive(customEfficiencyField.getText(),"Fuel Efficiency");
            double price = parsePositive(fuelPriceField.getText(),"Fuel Price");

            int t = (Integer)travelersSpinner.getValue();
            int d = (Integer)daysSpinner.getValue();

            double stay = parseNonNeg(accommodationField.getText(),"Stay");
            double food = parseNonNeg(foodPerDayField.getText(),"Food");
            double tolls=parseNonNeg(tollsField.getText(),"Tolls");
            double park=parseNonNeg(parkingField.getText(),"Parking");
            double see=parseNonNeg(sightseeingField.getText(),"Sightseeing");
            double misc=parseNonNeg(miscField.getText(),"Misc");

            double totalDist = roundTripBox.isSelected()?dist*2:dist;
            double fuelNeed = totalDist/eff;
            double fuelCost = fuelNeed*price;

            double stayCost = stay*d;
            double foodCost = food*t*d;
            double extra = tolls+park+see+misc;

            double total = fuelCost+stayCost+foodCost+extra;
            double perPerson = total/t;

            outputArea.setText(
                "Distance: "+dist+" km\nRound Trip: "+(roundTripBox.isSelected()?"Yes":"No")+
                "\nTotal Distance: "+totalDist+" km"+"\nFuel Needed: "+round(fuelNeed)+
                " L\nFuel Cost: ₹"+round(fuelCost)+
                "\n\nStay: ₹"+round(stayCost)+
                "\nFood: ₹"+round(foodCost)+
                "\nExtras: ₹"+round(extra)+
                "\n\nTotal Cost: ₹"+round(total)+
                "\nPer Person: ₹"+round(perPerson)+"\n"
            );

        } catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCSV(){
        if(outputArea.getText().isBlank()){
            JOptionPane.showMessageDialog(this,"Calculate first!"); return;
        }
        try{
            JFileChooser fc=new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("CSV","csv"));
            if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;

            String path=fc.getSelectedFile().getAbsolutePath();
            if(!path.endsWith(".csv")) path+=".csv";

            FileWriter f=new FileWriter(path);
            for(String s:outputArea.getText().split("\n")){
                if(s.contains(":")){
                    String[] a=s.split(":",2);
                    f.write(a[0]+","+a[1]+"\n");
                }
            }
            f.close();
            JOptionPane.showMessageDialog(this,"Exported Successfully!");
        }catch(IOException e){
            JOptionPane.showMessageDialog(this,"Saving Failed!");
        }
    }

    private void resetAll(){
        distanceField.setText("200");
        roundTripBox.setSelected(true);
        vehicleCombo.setSelectedIndex(0);
        customEfficiencyField.setText("15");
        customEfficiencyField.setEditable(false);
        fuelPriceField.setText("95");
        travelersSpinner.setValue(2);
        daysSpinner.setValue(2);
        accommodationField.setText("3000");
        foodPerDayField.setText("300");
        tollsField.setText("200");
        parkingField.setText("100");
        sightseeingField.setText("500");
        miscField.setText("300");
        outputArea.setText("Welcome! Fill details and click Calculate.\n");
    }

    private double parsePositive(String v,String n){
        double x=Double.parseDouble(v); if(x<=0) throw new IllegalArgumentException(n+" must be > 0"); return x;
    }
    private double parseNonNeg(String v,String n){
        double x=Double.parseDouble(v); if(x<0) throw new IllegalArgumentException(n+" must be ≥ 0"); return x;
    }
    private String round(double x){ return MONEY.format(new BigDecimal(x).setScale(2, RoundingMode.HALF_UP)); }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new TravelCostEstimatorApp().setVisible(true));
    }
}
