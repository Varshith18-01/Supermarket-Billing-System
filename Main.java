import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.*;
import java.util.*;

public class Main extends JFrame {
    static class Product {
        final String name; final long price; int stock;
        Product(String name,long price,int stock){this.name=name;this.price=price;this.stock=stock;}
        public String toString(){return name+" - Rs. "+price+" (stock: "+stock+")";}
    }
    private final java.util.List<Product> products=new ArrayList<>();
    private final Map<Product,Integer> cart=new LinkedHashMap<>();
    private final JComboBox<Product> choices=new JComboBox<>();
    private final JSpinner quantity=new JSpinner(new SpinnerNumberModel(1,1,10000,1));
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"Product","Price (Rs.)","Quantity","Amount (Rs.)"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    private final JLabel total=new JLabel();
    Main(){
        super("Supermarket Billing System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(850,480);setLocationRelativeTo(null);
        products.add(new Product("Rice (1 kg)",65,100));products.add(new Product("Milk (1 L)",60,50));products.add(new Product("Bread",40,40));products.add(new Product("Oil (1 L)",150,60));products.add(new Product("Sugar (1 kg)",45,80));
        for(Product p:products) choices.addItem(p);
        JPanel top=new JPanel();top.add(choices);top.add(quantity);button(top,"Add to cart",()->add());button(top,"Add product",()->newProduct());button(top,"Restock",()->restock());add(top,BorderLayout.NORTH);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=new JPanel();bottom.add(total);button(bottom,"Remove item",()->remove());button(bottom,"Clear",()->{cart.clear();refresh();});button(bottom,"Checkout",()->checkout());add(bottom,BorderLayout.SOUTH);refresh();
    }
    void button(JPanel panel,String name,Runnable action){JButton b=new JButton(name);b.addActionListener(e->action.run());panel.add(b);}
    void error(String s){JOptionPane.showMessageDialog(this,s);}
    void add(){Product p=(Product)choices.getSelectedItem();int n=(Integer)quantity.getValue();if(p==null)return;int count=cart.getOrDefault(p,0)+n;if(count>p.stock){error("Insufficient stock");return;}cart.put(p,count);refresh();}
    void remove(){int r=table.getSelectedRow();if(r>=0){cart.remove(new ArrayList<>(cart.keySet()).get(r));refresh();}}
    void newProduct(){try{String name=JOptionPane.showInputDialog(this,"Product name");if(name==null||name.trim().isEmpty())return;String price=JOptionPane.showInputDialog(this,"Price in whole rupees");if(price==null)return;String stock=JOptionPane.showInputDialog(this,"Stock quantity");if(stock==null)return;long p=Long.parseLong(price);int s=Integer.parseInt(stock);if(p<=0||p>1000000||s<0||s>1000000)throw new IllegalArgumentException();Product item=new Product(name.trim(),p,s);products.add(item);choices.addItem(item);}catch(IllegalArgumentException e){error("Enter valid positive price and nonnegative stock.");}}
    void restock(){Product p=(Product)choices.getSelectedItem();if(p==null)return;try{String v=JOptionPane.showInputDialog(this,"Additional stock");if(v==null)return;int n=Integer.parseInt(v);if(n<=0||n>1000000-p.stock)throw new IllegalArgumentException();p.stock+=n;choices.repaint();}catch(IllegalArgumentException e){error("Invalid stock quantity");}}
    long subtotal(){long s=0;for(Map.Entry<Product,Integer> e:cart.entrySet())s+=e.getKey().price*e.getValue();return s;}
    long discountPaise(long subtotal){return subtotal>1500?subtotal*10:0;}
    String money(long paise){return String.format(Locale.ROOT,"%d.%02d",paise/100,paise%100);}
    void refresh(){model.setRowCount(0);cart.forEach((p,n)->model.addRow(new Object[]{p.name,p.price,n,p.price*n}));long s=subtotal();total.setText("Total: Rs. "+money(s*100-discountPaise(s)));choices.repaint();}
    void checkout(){if(cart.isEmpty()){error("Cart is empty");return;}long s=subtotal();StringBuilder bill=new StringBuilder("SUPERMARKET INVOICE\n"+java.time.LocalDateTime.now()+"\n\n");cart.forEach((p,n)->bill.append(p.name).append(" x ").append(n).append(" = Rs. ").append(p.price*n).append('\n'));bill.append("\nSubtotal: Rs. ").append(money(s*100)).append("\nDiscount: Rs. ").append(money(discountPaise(s))).append("\nTotal: Rs. ").append(money(s*100-discountPaise(s)));JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new java.io.File("invoice-"+System.currentTimeMillis()+".txt"));if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;try{Files.write(chooser.getSelectedFile().toPath(),bill.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8),StandardOpenOption.CREATE_NEW);cart.forEach((p,n)->p.stock-=n);cart.clear();refresh();JOptionPane.showMessageDialog(this,bill.toString());}catch(Exception e){error("Could not save invoice: "+e.getMessage());}}
    public static void main(String[] args){SwingUtilities.invokeLater(()->new Main().setVisible(true));}
}
