import javax.swing.*; import java.awt.*; import java.lang.reflect.*; import 
java.util.*; import java.io.*;
public class G {
 static SplitMateApp app;
 static Object f(String n) throws Exception { Field 
x=SplitMateApp.class.getDeclaredField(n); x.setAccessible(true); return 
x.get(app); }
 static JDialog dialog() throws Exception { for(int k=0;k<40;k++){ 
Thread.sleep(150); for(Window w:Window.getWindows()) if(w instanceof JDialog && 
w.isShowing()) return (JDialog)w;} return null; }
 static String text(Container c){ StringBuilder sb=new StringBuilder(); 
for(Component x:c.getComponents()){ if(x instanceof JOptionPane) 
sb.append(((JOptionPane)x).getMessage()).append(' '); if(x instanceof Container) 
sb.append(text((Container)x)); } return sb.toString(); }
 static java.util.List<JButton> buttons(Container c){ java.util.List<JButton> 
l=new ArrayList<>(); for(Component x:c.getComponents()){ if(x instanceof JButton) 
l.add((JButton)x); if(x instanceof Container) l.addAll(buttons((Container)x)); } 
return l; }
 static void click(JDialog d, String label) throws Exception { for(JButton b: 
buttons(d.getContentPane())) if(label.equals(b.getText())){ 
SwingUtilities.invokeLater(b::doClick); Thread.sleep(500); return; } throw new 
RuntimeException("no button "+label); }
 static void call(String m){ SwingUtilities.invokeLater(()->{ try{ Method 
mm=SplitMateApp.class.getDeclaredMethod(m); mm.setAccessible(true); 
mm.invoke(app);}catch(Exception e){e.printStackTrace();} }); }
 @SuppressWarnings("unchecked")
 public static void main(String[] a) throws Exception {
  String mode=a[0];
  if(mode.equals("run")){
   FileManager fm=new FileManager("splitmate_data.txt"); Group g=fm.load();
   SwingUtilities.invokeAndWait(()->app=new SplitMateApp(g,fm));
   JTable t=(JTable)f("transactionTable");
   SwingUtilities.invokeAndWait(()->t.setRowSelectionInterval(0,0)); 
call("deleteTransaction");
   JDialog d=dialog(); System.out.println("M07 confirm text: "+text(d)); 
click(d,"No");
   System.out.println("M07 after No rows="+g.getTransactions().size());
   SwingUtilities.invokeAndWait(()->t.setRowSelectionInterval(0,0)); 
call("deleteTransaction"); d=dialog(); click(d,"Yes");
   System.out.println("M07 after Yes rows="+g.getTransactions().size());
   JList<String> ml=(JList<String>)f("memberList"); 
SwingUtilities.invokeAndWait(()->ml.setSelectedIndex(1));
   JButton rem=null; for(JButton b:buttons(app.getContentPane())) 
 if("Remove Selected".equals(b.getText())) rem=b; final JButton rb=rem;
   SwingUtilities.invokeLater(rb::doClick); d=dialog(); System.out.println("M11: "+text(d)); click(d,"OK");
   JList<Settlement> sl=(JList<Settlement>)f("settlementList"); 
System.out.println("M08 before: "+g.getSettlements()+" "+g.getBalances());
   SwingUtilities.invokeAndWait(()->sl.setSelectedIndex(0)); 
call("recordPayment"); d=dialog(); System.out.println("M08 confirm: "+text(d)); 
click(d,"Yes");
   System.out.println("M08 after: "+g.getSettlements()+" "+g.getBalances()+" status="+((JLabel)f("settleStatus")).getText());
   SwingUtilities.invokeAndWait(()->sl.clearSelection()); call("recordPayment"); 
d=dialog(); System.out.println("M12: "+text(d)); click(d,"OK");
   System.exit(0);
  } else if(mode.equals("reload")){
   Group g=new FileManager("splitmate_data.txt").load(); System.out.println("M09 reload: "+g.getTransactions().size()+" transactions, balances "+g.getBalances());
  } else if(mode.equals("main")){
   new Thread(()->Main.main(new String[0])).start();
   JDialog d=dialog(); System.out.println("M10: "+text(d)); click(d,"OK");
   d=dialog(); System.out.println("M10 next dialog: "+text(d));
   System.out.println("files: "+Arrays.toString(new File(".").list()));
   System.exit(0);
  }
 }}
