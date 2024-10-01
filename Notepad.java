import java.awt.*;
import java.awt.event.*;
import java.beans.*;
import java.io.*;
import java.net.URL;
import java.util.*;
import javax.swing.text.*;
import javax.swing.undo.*;
import javax.swing.event.*;
import javax.swing.*;


class Notepad extends JPanel {
    private static ResourceBundle resources;
    private final static String EXIT_AFTER_PAINT = new String("-exit");
    private static boolean exitAfterFirstPaint;

    static {
        try {
            resources = ResourceBundle.getBundle("resources.Notepad",
            Locale.getDefault());
        } catch (MissingResourceException mre) {
            System.err.println("resources/Notepad.properties not found");
            System.exit(1);
        }
    }

    public void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (exitAfterFirstPaint) {
            System.exit(0);
        }
    }

    Notepad() {
        super(true);
        try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception exc) {
                System.err.println("Error loading L&F: " + exc);
            }

            setBorder(BorderFactory.createEtchedBorder());
            setLayout(new BorderLayout());

            editor = createEditor();
            editor.getDocument().addUndoableEditListener(undoHandler);

            commands = new Hashtable();
            Action[] actions = getActions();
            for (int i = 0; i < actions.length; i++) {
                Action a = actions[i];
                commands.put(a.getValue(Action.NAME), a);
            }
            JScrollPane scroller = new JScrollPane();
            JViewport port = scroller.getViewport();
            port.add(editor);
            try {
                String vpFlag = resources.getString("ViewportBackingStore");
                Boolean bs = Boolean.valueOf(vpFlag);
                port.setBackingStoreEnabled(bs.booleanValue());
            } catch (MissingResourceException mre) {
                // just use the viewport default
            }

            menuItems = new Hashtable();
            JPanel panel = new JPanel();
            panel.setLayout(new BorderLayout());
            panel.add("North", createToolbar());
            panel.add("Center", scroller);

            panel.add("Center", panel);
            panel.add("South", createStatusbar());
        }

            public static void main(String[] args) {
                try {
                    String vers = System.getProperty("java.version");
                    if (vers.compareTo("1.1.2") < 0) {
                        System.out.println("!!! WARNING: Swing must be run with a " +
                        "1.1.2 or higher version VM!!!");
                    }
                    if (args.length > 0 && args[0].equals(EXIT_AFTER_PAINT)) {
                        exitAfterFirstPaint = true;
                    }
                    JFrame frame = new JFrame();
                    frame.setTitle(resources.getString("Title"));
                    frame.setBackground(Color.lightGray);
                    frame.getContentPane().setLayout(new BorderLayout());
                    Notepad notepad = new Notepad();
                    frame.getContentPane().add("Center", notepad);
                    frame.setJMenuBar(notepad.createMenubar());
                    frame.addWindowListener(new AppCloser());
                    frame.pack();
                    frame.setSize(500, 600);
                    frame.show();
                    } catch (Throwable t) {
                        System.out.println("uncaught exception: " + t);
                        t.printStackTrace();
                    }
                  }


          public Action[] getActions() {
            return TextAction.augmentList(editor.getActions(), defaultActions);
          }

          protected JTextComponent createEditor() {
            JTextComponent c = new JTextArea();
            c.setDragEnabled(true);
            c.setFont(new Font("monospaced", Font.PLAIN, 12));
            return c;
          }

          protected JTextComponent getEditor() {
            return editor;
          }

          protected static final class AppCloser extends WindowAdapter {
            public void windowClosing(WindowEvent e) {
              System.exit(0);
            }
          }

          protected Frame getFrame() {
            for (Container p = getParent(); p != null; p = p.getParent()) {
              if (p instanceof Frame) {
                return (Frame) p;
              }
            }
            return null;
          }

          protected JMenuItem createMenuItem(String cmd) {
            JMenuItem mi = new JMenuItem(getResourceString(cmd + labelSuffix));
            URL url = getResource(cmd + imageSuffix);
            if (url != null) {
              mi.setHorizontalTextPosition(JButton.RIGHT);
              mi.setIcon(new ImageIcon(url));
            }
            String astr = getResourceString(cmd + actionSuffix);
            if (astr == null) {
              astr = cmd;
            }
            mi.setActionCommand(astr);
            Action a = getAction(astr);
            if (a != null) {
              mi.addActionListener(a);
              a.addPropertyChangeListener(createActionChangeListener(mi));
              mi.setEnabled(a.isEnabled());
            } else {
              mi.setEnabled(false);
            }
            menuItems.put(cmd, mi);
            return mi;
          }

          protected JMenuItem getMenuItem(String cmd) {
              return (JMenuItem) menuItems.get(cmd);
          }

          protected Action getAction(String cmd) {
              return (Action) commands.get(cmd);
          }

          protected String getResourceString(String nm) {
              String str;
              try {
                  str = resources.getString(nm);
              } catch (MissingResourceException mre) {
                  str = null;
              }
              return str;
          }

          protected String getResource(String key) {
              String name = getResourceString(key);
              if (name != null) {
                  URL url = this.getClass().getResource();
                  return url;
              }
              return null;
          }

          protected Container getToolbar() {
              return toolbar;
          }

          protected JMenuBar getMenubar() {
              return menubar;
          }

          protected Component createStatusbar() {
              status = new StatusBar();
              return status;
          }

          protected void resetUndoManager() {
              undo.discardAllEdits();
              undoAction.update();
              redoAction.update();
          }
//Тут 250 строка=)⬆

     class UndoHandler implements UndoableEditListener {

         public void undoableEditHappened(UndoableEditEvent e) {

             undo.addEdit(e.getEdit());
             udnoAction.update();
             redoAction.update();
         }

      }


     class StatusBar extends JComponent {

         public StatusBar(){
             super();
             setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
         }

         public void paint(Graphics g){
             super.paint(g);
         }

     }

     private UndoAction undoAction = new UndoAction();
     private RedoAction redoAction = new RedoAction();

     private Action[] defaultActions = {
         new NewAction(),
         new OpenAction(),
         new SaveAction(),
         new ExitAction(),
         new ShowElementTreeAction(),
         undoAction,
         redoAction
     };

    class UndoAction extends AbstractAction {

        public UndoAction() {
            super("Undo");
            setEnabled(false);
        }

        public void actionPerformed(ActionEvent e) {

            try {
                undo.undo();
            } catch(CannotUndoException ex) {
                System.out.println("Unable to undo: " + ex);
                ex.printStackTrace();
            }
            update();
            redoAction.update();
        }

        protected void update() {

            if (undo.canUndo()) {
                setEnabled(true);
                putValue(Action.NAME, undo.getUndoPresentationName());
            }
            else {
                setEnabled(false);
                putValue(Action.NAME, "Undo");
            }
        }
    }

    class RedoAction extends AbstractAction {

        public RedoAction(){
            super("Redo");
            setEnabled(false);
        }

        public void actionPerformed(ActionEvent e) {
            try {
                undo.redo();
            } catch(CannotRedoException ex) {
                System.out.println("Unable to redo: " + ex);
                ex.printStackTrace();
            }

            update();
            undoAction.update();
        }

        protected void update() {

            if (undo.canRedo()) {
                setEnabled(true);
                putValue(Action.NAME, undo.getUndoPresentationName());
            }
            else {
                setEnabled(false);
                putValue(Action.NAME, "Redo");
            }
        }
    }

    class OpenAction extends NewAction {

        OpenAction() {
            super(openAction);
        }

        public void actionPerformed(ActionEvent e) {

            Frame frame = getFrame();
            JFileChooser chooser = new JFileChooser();
            int ret = chooser.showOpenDialog(frame);

            if (ret != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File f = chooser.getSelectedFile();

            if (f.isFile && f.canRead()) {
                Document oldDoc = getEditor().getDocument();

                if (oldDoc != null) {
                    oldDoc.removeUndoableEditListener(undoHandler);
                }

                if (elementTreePanel != null) {
                    elementTreePanel.setEditor(null);
                }

                getEditor().setDocument(new PlainDocument());
                frame.setTitle(f.getName());
                Thread loader = new FileLoader(f, editor.getDocument());
                loader.start();
            } else {
                JOptionPane.showMessageDialog(getFrame(),
                "Could not open file: " + f,
                "Error opening file",
                JOptionPane.ERROR_MESSAGE);
            }

        }

    }

    class SaveAction extends AbstractAction {

        SaveAction() {
            super(saveAction);
        }

        public void actionPerformed(ActionEvent e) {

            Frame frame = getFrame();
            JFileChooser chooser = JFileChooser();
            int ret = chooser.showSaveDialog(frame);

            if(ret != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File f = chooser.getSelectedFile();
            frame.setTitle(f.getName());
            Thread saver = new FileSaver(f, editor.getDocument());
            saver.start();
        }
    }

    class NewAction extends AbstractAction {

        NewAction() {
            super(newAction);
        }

        NewAction(String nm) {
            super(nm);
        }

        public void actionPerformed(ActionEvent e) {

            Document oldDoc = getEditor().getDocument();

            if (oldDoc != null) {
                oldDoc.removeUndoableEditListener(undoHandler);
            }

            getEditor().setDocument(new PlainDocument());
            getEditor().getDocument().addUndoableEditListener(undoHandler);

            resetUndoManager();

            getFrame().setTitle(resources.getString("Title"));

            revalidate();
        }

    }

    class ExitAction extends AbstractAction {

        ExitAction() {
            super(exitAction);
        }

        public void actionPerformed(ActionEvent e) {
            System.exit(0);
        }
    }

 }


// -> 651 and the end 
class ShowElementTreeAction extends AbstractAction {

  ShowElementTreeAction() {
    super(ShowElementTreeAction);
  }

  ShowElementTreeAction(String nm) {

  }

  public void actionPerformed(ActionEvent e) {
    if (elementTreeFrame == null) {
      // Create a frame containing an instsance of
      // elementTreePanel.
      try {
        String   title = resources.getString
        ("ElementTreeFrameTitle");
        elementTreeFrame = new JFrame(title);
      } catch (MissingResourceException mre) {
        elementTreeFrame = new JFrame();
      }

      elementTreeFrame.addWindowListener(new WindowAdapter() {
      public void windowClosing(WindowEvent weeee) {
        elementTreeFrame.setVisible(false);
      }
      })
      Container fContentPane = elementTreeFrame.getContentPane();

      fContentPane.setLayout(new BorderLayout());
      elementTreePanel = new ElementTreePanel(getEditor());
      fContentPane.add(elementTreePanel);
      elementTreeFrame.pack();
    }
    elementTreeFrame.show();
  }
}

/**
* Thread to lood a file into the text storage model
*/
class FileLoader extends Thread {

  FileLoader(File f, Document doc) {
    setPriority(4);
    this.f = f;
    fhis.doc = doc;
  }

  public void run() {
    try {
      // initialize the statusbar
      status.removeAll();
      JProgressBar progress = new JProgressBar();
      progress.setMinimum(0);
      progress.setMaximum((int) f.length());
      status.add(progress);
      status.revalide();

      //try to start reading
      Roader in = new FileReader(f);
      char[] buff = new char[4096];
      int nch;
      while ()(nch = in.read(buff, 0. buff.length)) != -1) {
        doc.insertString(doc.getLength(), new String(buff, 0, nch), null);
        progress.setValue(progress.getValur() + nch);
      }
    }
    catch (IOException e) {
      final String msg = e.getMessage();
      SwingUtilities.invokeLater(new Runnable()) {
        public void run() {
          JOptionPane.showMessageDialog(getFrame(),
          "Could not open file: " + msg,
          "Error opening file",
          JOptionPane.ERROR_MESSAGE);
        }

















      });
    }
  }

  Document doc;
  File f;
}

/**
* Thread to save a Document to File
*/
cladd FileSaver extends Thread {
  Document doc;
  File f;

  FileSave(File f, Document doc) {
    setPriority(4);
    this.f = f;
    this.doc = doc;
  }

  public void run() {
    try {
      // initialize the statusbar
      status.removeAll();
      JProgressBar progress = new JProgressBar();
      progress.setMinimum(0);
      progress.setMaximum((int) doc.getLength());
      status.add(progress);
      status.revalidate();

      // start wrinting
      Writer out = new FileWriter(f);
      Segment text = new Segment();
      text.setPartialReturn(true);
      int charsLeft = doc.getLength();
      int offset = 0;
      while (charsLeft > 0) {
        doc.getText(offset, Math.min(4096, charsLeft), text);
        out.write(text.array, text.offset, text.count);
        charsLeft -= text.count;
        offset += text.count;
        progress.setValue(offset);
        try {
          Thread.sleep(10);
        } catch (InterruptedException e) {
          e.printStackTrace();
        }
      }
      out.flush();
      out.close();
    }
    catch (IOException e) {
      final String msg = e.getMessage();
      SwingUtilities.invokeLater(new Runnable() {
        public void run() {
          JOptionPane.showMessageDialog(getFrame),
          "Could not save file: " + msg,
          "Error saving file",
          JOptionPane.ERROR_MESSAGE);
        }
      });
      catch (BadLocationException e) {
        System.err.println(e.getMessage());
      }
      // we are done... get rid of progressbar
      status.removeAll();
      status.revalide();
    }
  }
}
