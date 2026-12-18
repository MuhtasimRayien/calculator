import javax.swing.*;
import java.awt.*;

public class Main{
    public static void main(String[] args){

        Font font=new Font("Arial",Font.PLAIN,30);

        JFrame frame=new JFrame("Calculator");
        frame.setLayout(null);
        frame.setSize(500,650);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTextField textField=new JTextField();
        textField.setBounds(20,25,450,50);
        textField.setFont(font);
        textField.setEditable(false);

        // ---- NEW: matrix-mode state, toggle button, info label, grid panel ----
        class MatrixState{
            boolean active=false;
            int rows, cols, curRow, curCol;
            double[][] data;
            JTextField[][] cells;
        }
        final MatrixState matState=new MatrixState();

        JButton matButton=new JButton("MAT");
        matButton.setBounds(20,85,100,50);
        matButton.setFont(new Font("Arial",Font.BOLD,16));
        matButton.setFocusable(false);

        JLabel infoLabel=new JLabel("");
        infoLabel.setBounds(130,85,340,50);
        infoLabel.setFont(new Font("Arial",Font.PLAIN,16));

        JPanel matrixGridPanel=new JPanel();
        matrixGridPanel.setBounds(20,610,450,130);
        matrixGridPanel.setVisible(false);

        matButton.addActionListener(e->{
            if(!matState.active){
                try{
                    int r=Integer.parseInt(JOptionPane.showInputDialog(frame,"Number of rows:"));
                    int c=Integer.parseInt(JOptionPane.showInputDialog(frame,"Number of columns:"));
                    if(r<=0 || c<=0) throw new NumberFormatException();

                    matState.rows=r;
                    matState.cols=c;
                    matState.data=new double[r][c];
                    matState.cells=new JTextField[r][c];
                    matState.curRow=0;
                    matState.curCol=0;
                    matState.active=true;

                    matrixGridPanel.removeAll();
                    matrixGridPanel.setLayout(new GridLayout(r,c,4,4));
                    for(int i=0;i<r;i++){
                        for(int j=0;j<c;j++){
                            JTextField cell=new JTextField("0");
                            cell.setEditable(false);
                            cell.setHorizontalAlignment(JTextField.CENTER);
                            matState.cells[i][j]=cell;
                            matrixGridPanel.add(cell);
                        }
                    }

                    textField.setText("");
                    infoLabel.setText("Row 1, Col 1 — type value, press =");
                    matButton.setText("EXIT");
                    frame.setSize(500,780);
                    matrixGridPanel.setVisible(true);
                    frame.revalidate();
                    frame.repaint();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(frame,"Enter valid whole numbers for size","Error",JOptionPane.ERROR_MESSAGE);
                }
            }
            else{
                matState.active=false;
                matrixGridPanel.setVisible(false);
                infoLabel.setText("");
                textField.setText("");
                matButton.setText("MAT");
                frame.setSize(500,650);
                frame.revalidate();
                frame.repaint();
            }
        });
        // ---- end matrix-mode setup ----

        JPanel panel=new JPanel();
        panel.setLayout(new GridLayout(5,5,10,10));
        panel.setBounds(20,150,460,450);
        panel.setBackground(Color.GRAY);

        JButton[] numberButton=new JButton[10];
        JButton[] operatorButton=new JButton[15];

        for(int i=0; i<10; i++){
            numberButton[i]=new JButton(String.valueOf(i));
            final int buttonIndex=i;

            numberButton[i].addActionListener(e->{
                textField.setText(textField.getText()+buttonIndex);
            });
            numberButton[i].setFont(font);
            numberButton[i].setFocusable(false);
            numberButton[i].setVisible(true);
        }

        JButton addButton=new JButton("+");
        addButton.addActionListener(e->{
            textField.setText(textField.getText().concat("+"));
        });

        JButton subButton=new JButton("-");
        subButton.addActionListener(e->{
            textField.setText(textField.getText().concat("-"));
        });

        JButton mulButton=new JButton("X");
        mulButton.addActionListener(e->{
            textField.setText(textField.getText().concat("*"));
        });

        JButton divButton=new JButton("/");
        divButton.addActionListener(e->{
            textField.setText(textField.getText().concat("/"));
        });

        JButton powButton=new JButton("^");
        powButton.addActionListener(e->{
            textField.setText(textField.getText().concat("^"));
        });

        JButton foButton=new JButton("(");
        foButton.addActionListener(e->{
            textField.setText(textField.getText().concat("("));
        });

        JButton fcButton=new JButton(")");
        fcButton.addActionListener(e->{
            textField.setText(textField.getText().concat(")"));
        });

        JButton soButton=new JButton("{");
        soButton.addActionListener(e->{
            textField.setText(textField.getText().concat("{"));
        });

        JButton scButton=new JButton("}");
        scButton.addActionListener(e->{
            textField.setText(textField.getText().concat("}"));
        });

        JButton toButton=new JButton("[");
        toButton.addActionListener(e->{
            textField.setText(textField.getText().concat("["));
        });

        JButton tcButton=new JButton("]");
        tcButton.addActionListener(e->{
            textField.setText(textField.getText().concat("]"));
        });

        JButton delButton=new JButton("DEL");
        delButton.setBackground(new Color(0xFAAF00));
        delButton.addActionListener(e->{
            String string=textField.getText();
            textField.setText("");
            for(int i=0; i<string.length()-1; i++) {
                textField.setText(textField.getText() + string.charAt(i));
            }
        });

        JButton clrButton=new JButton("AC");
        clrButton.setBackground(new Color(0xFAAF00));
        clrButton.addActionListener(e->{
            textField.setText("");
        });

        JButton eqButton=new JButton("=");
        eqButton.addActionListener(e->{
            if(matState.active){
                // ---- NEW: "=" acts as Enter — commit current cell, advance cursor ----
                try{
                    double val=Double.parseDouble(textField.getText());
                    matState.data[matState.curRow][matState.curCol]=val;
                    matState.cells[matState.curRow][matState.curCol].setText(String.valueOf(val));
                    textField.setText("");

                    matState.curCol++;
                    if(matState.curCol==matState.cols){
                        matState.curCol=0;
                        matState.curRow++;
                    }

                    if(matState.curRow==matState.rows){
                        infoLabel.setText("Matrix complete!");
                        matState.active=false;
                        matButton.setText("MAT");
                        // matState.data now holds the full matrix, ready for
                        // add/multiply/determinant/etc. operations
                    }
                    else{
                        infoLabel.setText("Row "+(matState.curRow+1)+", Col "+(matState.curCol+1)+" — type value, press =");
                    }
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(frame,"Enter a valid number","",JOptionPane.ERROR_MESSAGE);
                }
                // ---- end matrix commit logic ----
            }
            else{
                expressionEvaluation a=new expressionEvaluation();
                try{
                    double result=a.evaluateUsingTwoStacks(textField.getText());
                    String string;
                    if(result==Math.floor(result) && Math.abs(result)<1e15){
                        string=String.valueOf((long)result);
                    }
                    else{
                        string=String.valueOf(result);
                    }
                    textField.setText(string);
                }
                catch(Exception exeption){
                    JOptionPane.showMessageDialog(null,"MATH ERROR: "+exeption.getMessage(),"",JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton decButton=new JButton(".");
        decButton.addActionListener(e->{
            textField.setText(textField.getText().concat("."));
        });

        operatorButton[0]=toButton;
        operatorButton[1]=soButton;
        operatorButton[2]=scButton;
        operatorButton[3]=delButton;
        operatorButton[4]=clrButton;
        operatorButton[5]=tcButton;
        operatorButton[6]=foButton;
        operatorButton[7]=fcButton;
        operatorButton[8]=divButton;
        operatorButton[9]=mulButton;
        operatorButton[10]=subButton;
        operatorButton[11]=addButton;
        operatorButton[12]=powButton;
        operatorButton[13]=decButton;
        operatorButton[14]=eqButton;

        for(int i=0; i<15; i++){
            operatorButton[i].setFont(font);
            operatorButton[i].setFocusable(false);
            operatorButton[i].setVisible(true);
        }

        operatorButton[3].setFont(new Font("Arial",Font.BOLD,20));
        operatorButton[4].setFont(new Font("Arial",Font.BOLD,30));


        for(int i=0; i<5; i++) {
            panel.add(operatorButton[i]);
        }
        for(int j=0; j<3; j++){
            for(int i=5+j*2; i<7+j*2; i++){
                panel.add(operatorButton[i]);
            }
            for(int i=7-j*3; i<=9-j*3; i++){
                panel.add(numberButton[i]);
            }
        }
        for(int i=11; i<14; i++){
            panel.add(operatorButton[i]);
        }
        panel.add(numberButton[0]);
        panel.add(operatorButton[14]);

        frame.add(panel);
        frame.add(textField);
        frame.add(matButton);
        frame.add(infoLabel);
        frame.add(matrixGridPanel);

        frame.setVisible(true);

    }
}
