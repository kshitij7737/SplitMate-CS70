import javax.swing.*; import java.awt.*; import java.lang.reflect.*; import 
java.util.*; import javax.imageio.*; import java.io.*;
public class D {
 static SplitMateApp app; static Robot robot;
 static Object f(String n) throws Exception { Field 
x=SplitMateApp.class.getDeclaredField(n); x.setAccessible(true); return 
x.get(app); }
 static JDialog dialog() throws Exception { for(int k=0;k<40;k++){ 
Thread.sleep(150); for(Window w:Window.getWindows()) if(w instanceof JDialog && 
w.isShowing()) return (JDialog)w;} return null; }
 static String text(Container c){ StringBuilder sb=new StringBuilder(); 
for(Component x:c.getComponents()){ if(x instanceof JOptionPane) 
sb.append(((JOptionPane)x).getMessage()); if(x instanceof Container) 
sb.append(text((Container)x)); } return sb.toString(); }
 static java.util.List<JButton> buttons(Container c){ java.util.List<JButton> 
l=new ArrayList<>(); for(Component x:c.getComponents()){ if(x instanceof JButton) 
l.add((JButton)x); if(x instanceof Container) l.addAll(buttons((Container)x)); } 
return l; }
 static void click(JDialog d, String label) throws Exception { for(JButton b: 
buttons(d.getContentPane())) if(label.equals(b.getText())){ 
SwingUtilities.invokeLater(b::doClick); Thread.sleep(500); return; } throw new 
RuntimeException("no button "+label); }
 static void callLater(String m){ SwingUtilities.invokeLater(()->{ try{ Method 
mm=SplitMateApp.class.getDeclaredMethod(m); mm.setAccessible(true); 
mm.invoke(app);}catch(Exception e){e.printStackTrace();} }); }
 static void tab(int i) throws Exception { SwingUtilities.invokeAndWait(()->
((JTabbedPane)app.getContentPane().getComponent(1)).setSelectedIndex(i)); 
Thread.sleep(600); }
 static void snap(String n) throws Exception { Thread.sleep(500); 
ImageIO.write(robot.createScreenCapture(app.getBounds()),"png",new File(n)); }
 static String balances() throws Exception { javax.swing.table.DefaultTableModel 
m=(javax.swing.table.DefaultTableModel)f("balanceTableModel"); StringBuilder 
sb=new StringBuilder(); for(int r=0;r<m.getRowCount();r++) 
sb.append(m.getValueAt(r,0)).append(' ').append(m.getValueAt(r,5)).append(' ').append(m.getValueAt(r,6)).append(" | "); return sb.toString(); }
 static String settles() throws Exception { DefaultListModel<?> m=
(DefaultListModel<?>)f("settlementListModel"); StringBuilder sb=new 
StringBuilder(); for(int i=0;i<m.size();i++) sb.append(m.get(i)).append(" | "); 
return sb.toString()+" status="+((JLabel)f("settleStatus")).getText(); }
 @SuppressWarnings("unchecked")
 public static void main(String[] a) throws Exception {
  for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) if 
(info.getName().equals("Nimbus")) UIManager.setLookAndFeel(info.getClassName());
   robot=new Robot();
  FileManager fm=new FileManager("splitmate_data.txt"); Group g=fm.load();
  SwingUtilities.invokeAndWait(()->{ app=new SplitMateApp(g,fm); 
app.setLocation(140,70); });
  System.out.println("header: "+((JLabel)f("headerTotal")).getText());
  tab(2); System.out.println("BEFORE balances: "+balances()); 
System.out.println("BEFORE settle: "+settles()); snap("d_settle_before.png");
  tab(1);
  SwingUtilities.invokeAndWait(()->{ try{
    ((JTextField)f("descField")).setText("Electricity bill");
    ((JComboBox<Category>)f("categoryBox")).setSelectedItem(Category.RENT_BILLS);
    ((JTextField)f("amountField")).setText("1500");
    ((JComboBox<String>)f("paidByBox")).setSelectedItem("Kabir");
    ((JComboBox<String>)f("splitTypeBox")).setSelectedIndex(2);
    ArrayList<JCheckBox> ch=(ArrayList<JCheckBox>)f("participantChecks"); 
ArrayList<JTextField> v=(ArrayList<JTextField>)f("participantValues");
    String[] vals={"30","30","30",""}; for(int i=0;i<4;i++){ 
v.get(i).setText(vals[i]); ch.get(i).setSelected(i<3);}
    System.out.println("date field default: "+
((JTextField)f("dateField")).getText()+"  hint: "+
((JLabel)f("splitHint")).getText());
  }catch(Exception e){throw new RuntimeException(e);} });
  tab(0); snap("members.png");
  JButton add=buttons(app).stream().filter(b->"Add Member".equals(b.getText())).findFirst().get();
  for(Component c:add.getParent().getComponents()) if(c instanceof JTextField) ((JTextField)c).setText("aman");
  SwingUtilities.invokeLater(add::doClick); JDialog msg=dialog(); System.out.println("M04 "+text(msg)); click(msg,"OK");
  tab(1); JTextField amount=(JTextField)f("amountField"); JTextField date=(JTextField)f("dateField");
  amount.setText("15OO"); callLater("addExpense"); msg=dialog();System.out.println("M01 "+text(msg));click(msg,"OK");
  amount.setText("1500");String today=date.getText();date.setText(java.time.LocalDate.now().plusDays(1).toString());
  ((ArrayList<JTextField>)f("participantValues")).get(2).setText("40");
  callLater("addExpense");msg=dialog();System.out.println("M02 "+text(msg));click(msg,"OK");date.setText(today);
  ((ArrayList<JTextField>)f("participantValues")).get(2).setText("20");callLater("addExpense");msg=dialog();System.out.println("M03 "+text(msg));click(msg,"OK");
  ((ArrayList<JTextField>)f("participantValues")).get(2).setText("30");
  snap("d_form.png");
  callLater("addExpense"); JDialog d=dialog(); System.out.println("ERROR shown: "+text(d)); Thread.sleep(400);
  ImageIO.write(robot.createScreenCapture(d.getBounds()),"png",new 
File("d_error.png")); click(d,"OK");
  SwingUtilities.invokeAndWait(()->{ try{ 
((ArrayList<JTextField>)f("participantValues")).get(2).setText("40"); 
}catch(Exception e){} });
  callLater("addExpense"); Thread.sleep(900);
  JDialog extra=null; for(Window w:Window.getWindows()) if(w instanceof JDialog 
&& w.isShowing()) extra=(JDialog)w;
  System.out.println("dialog after fix: "+(extra==null?"none (added)":text(extra)));
  System.out.println("transactions now: "+g.getTransactions().size()+"  header: "+((JLabel)f("headerTotal")).getText());
  snap("d_expenses_after.png");
  tab(2); System.out.println("AFTER balances: "+balances()); 
System.out.println("AFTER settle: "+settles()); snap("d_settle_after.png");
  JList<Settlement> sl=(JList<Settlement>)f("settlementList"); 
SwingUtilities.invokeAndWait(()->sl.setSelectedIndex(0));
  callLater("recordPayment"); d=dialog(); System.out.println("CONFIRM: "+text(d)); click(d,"Yes");
  System.out.println("AFTER payment balances: "+balances()); 
System.out.println("AFTER payment settle: "+settles());
   tab(3); System.out.println("SUMMARY total="+
((JLabel)f("totalCard")).getText()+" count="+((JLabel)f("countCard")).getText()+" avg="+((JLabel)f("averageCard")).getText()+" largest="+
((JLabel)f("largestCard")).getText().replaceAll("<[^>]+>"," ")); 
snap("d_summary.png");
  System.exit(0);
 }}
