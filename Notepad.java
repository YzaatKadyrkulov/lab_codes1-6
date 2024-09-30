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

     public static void main(String[] args) {

     }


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
