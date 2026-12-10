import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SudokuGUI extends JFrame {

    // Colors
    private final Color cream = new Color(245, 238, 233);
    private final Color burgundy = new Color(121, 62, 80);
    private final Color pink = new Color(229, 200, 206);
    private final Color beige = new Color(234, 219, 214);
    private final Color green = new Color(30, 120, 65);

    // Board and controls
    private final JTextField[][] cells = new JTextField[9][9];
    private final JComboBox<String> puzzleBox = new JComboBox<>();
    private final JRadioButton seqRadio = new JRadioButton("Sequential", true);
    private final JRadioButton parRadio = new JRadioButton("Parallel");

    // Result labels
    private final JLabel seqLabel = new JLabel("-- ms");
    private final JLabel parLabel = new JLabel("-- ms");
    private final JLabel speedLabel = new JLabel("-- x");
    private final JLabel seqValid = new JLabel("Valid: --");
    private final JLabel parValid = new JLabel("Valid: --");
    private final JLabel status = new JLabel("Select a puzzle");
    private final JLabel title = new JLabel("Puzzle Board");

    // Buttons
    private final JButton open = button("Open puzzle", pink);
    private final JButton run = button("Run solver", burgundy);
    private final JButton reset = button("Reset board", beige);
    private final JButton edit = button("Edit puzzle", pink);
    private final JButton batch = button("Batch statistics", beige);

    // Original solvers
    private final SudokuSolver sequential = new SequentialSudokuSolver();
    private final SudokuSolver parallel = new ParallelSudokuSolver();

    private List<Path> files = new ArrayList<>();
    private SudokuBoard original;
    private Result seqResult, parResult;
    private boolean editing, busy;

    private static final int RUNS = 10;
    private static final int WARMUPS = 3;

    // 1. GUI Constructor
    public SudokuGUI() {
        setTitle("Sudoku | Performance Lab");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(20, 15));
        main.setBackground(cream);
        main.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        main.add(controls(), BorderLayout.WEST);
        main.add(boardPanel(), BorderLayout.CENTER);
        main.add(results(), BorderLayout.SOUTH);
        setContentPane(main);

        open.addActionListener(e -> load());
        run.addActionListener(e -> solve());
        reset.addActionListener(e -> resetBoard());
        edit.addActionListener(e -> toggleEdit());
        batch.addActionListener(e -> batch());

        loadPuzzleList();
        setBusy(false);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // 2. Create styled buttons
    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(color.equals(burgundy) ? Color.WHITE : burgundy);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(230, 38));
        b.setPreferredSize(new Dimension(230, 38));
        return b;
    }

    // 3. Control panel
    private JPanel controls() {
        JPanel p = new JPanel();
        p.setBackground(cream);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(230, 440));

        JLabel heading = new JLabel("Sudoku Solver");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(burgundy);

        p.add(heading);
        p.add(Box.createVerticalStrut(20));
        p.add(new JLabel("Choose your puzzle"));

        puzzleBox.setMaximumSize(new Dimension(230, 32));
        p.add(puzzleBox);
        p.add(Box.createVerticalStrut(8));
        p.add(open);
        p.add(Box.createVerticalStrut(25));

        JLabel method = new JLabel("Solving method");
        method.setFont(new Font("Arial", Font.BOLD, 14));
        method.setForeground(burgundy);

        p.add(method);
        p.add(Box.createVerticalStrut(10));

        ButtonGroup group = new ButtonGroup();
        group.add(seqRadio);
        group.add(parRadio);

        for (JRadioButton b : new JRadioButton[]{seqRadio, parRadio}) {
            b.setBackground(cream);
            b.setForeground(burgundy);
            p.add(b);
        }

        p.add(Box.createVerticalStrut(20));

        for (JButton b : new JButton[]{run, reset, edit, batch}) {
            p.add(b);
            p.add(Box.createVerticalStrut(8));
        }

        for (Component c : p.getComponents()) {
            if (c instanceof JComponent)
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        return p;
    }

    // 4. Create Sudoku board
    private JPanel boardPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(cream);

        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(burgundy);
        p.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 3));
        grid.setPreferredSize(new Dimension(405, 405));

        for (int br = 0; br < 3; br++) {
            for (int bc = 0; bc < 3; bc++) {
                JPanel block = new JPanel(new GridLayout(3, 3));
                block.setBorder(BorderFactory.createLineBorder(burgundy));

                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        JTextField f = new JTextField();
                        f.setHorizontalAlignment(JTextField.CENTER);
                        f.setEditable(false);
                        f.setFocusable(false);
                        f.setBorder(BorderFactory.createLineBorder(beige));

                        cells[br * 3 + r][bc * 3 + c] = f;
                        block.add(f);
                    }
                }
                grid.add(block);
            }
        }

        JLabel legend = new JLabel("Pink: Given numbers     Cream: Other cells");
        legend.setFont(new Font("Arial", Font.PLAIN, 12));
        legend.setForeground(burgundy);

        p.add(grid, BorderLayout.CENTER);
        p.add(legend, BorderLayout.SOUTH);
        return p;
    }

    // 5. Performance results panel
    private JPanel results() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(cream);

        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setBackground(cream);

        cards.add(resultBox("Sequential", seqLabel, seqValid));
        cards.add(resultBox("Parallel", parLabel, parValid));
        cards.add(resultBox("Speedup", speedLabel, new JLabel("Performance ratio")));

        status.setForeground(burgundy);
        status.setFont(new Font("Arial", Font.PLAIN, 13));

        p.add(cards, BorderLayout.CENTER);
        p.add(status, BorderLayout.SOUTH);
        return p;
    }

    private JPanel resultBox(String name, JLabel value, JLabel detail) {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 5));
        p.setBackground(beige);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel label = new JLabel(name);
        label.setForeground(burgundy);

        value.setForeground(burgundy);
        value.setFont(new Font("Arial", Font.BOLD, 20));
        detail.setForeground(burgundy);
        detail.setFont(new Font("Arial", Font.PLAIN, 13));

        p.add(label);
        p.add(value);
        p.add(detail);
        return p;
    }

    // 6. Load puzzles
    private void loadPuzzleList() {
        try {
            files = SudokuIO.listPuzzleFiles("puzzles");

            for (Path file : files)
                puzzleBox.addItem(file.getFileName().toString());

            if (!files.isEmpty()) load();
            else status.setText("No puzzles found.");

        } catch (Exception ex) {
            error(ex);
        }
    }

    private void load() {
        int i = puzzleBox.getSelectedIndex();
        if (i < 0) return;

        try {
            original = SudokuIO.loadFromFile(files.get(i));
            title.setText(files.get(i).getFileName().toString());
            resetBoard();
            status.setText("Puzzle loaded. Ready to solve.");
        } catch (Exception ex) {
            error(ex);
        }
    }

    // 7. Display board
    private void display(SudokuBoard board) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                JTextField f = cells[r][c];
                int v = board.get(r, c);
                boolean given = original.get(r, c) != 0;

                f.setText(v == 0 ? "" : String.valueOf(v));
                f.setForeground(given ? burgundy : Color.DARK_GRAY);
                f.setFont(new Font("Arial", given ? Font.BOLD : Font.PLAIN, 22));

                if (given)
                    f.setBackground(pink);
                else
                    f.setBackground((r / 3 + c / 3) % 2 == 0
                            ? new Color(255, 252, 247) : cream);
            }
        }
    }

    // 8. Reset board
    private void resetBoard() {
        if (original == null) return;

        editing = false;
        edit.setText("Edit puzzle");
        display(original);
        clear();
        setBusy(false);
        status.setText("Board reset.");
    }

    // 9. Edit and save puzzle
    private void toggleEdit() {
        if (!editing) {
            if (original == null) original = new SudokuBoard();

            editing = true;
            display(original);
            edit.setText("Save puzzle");
            clear();
            status.setText("Enter 1-9; blank or 0 means empty.");

        } else {
            SudokuBoard candidate = new SudokuBoard();

            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    String s = cells[r][c].getText().trim();

                    if (s.isEmpty() || s.equals("0")) continue;

                    if (!s.matches("[1-9]")) {
                        status.setText("Use one digit 1-9 per cell.");
                        return;
                    }

                    candidate.set(r, c, Integer.parseInt(s));
                }
            }

            if (!candidate.hasNoConflicts()) {
                status.setText("Invalid puzzle: repeated digits.");
                return;
            }

            original = candidate;
            editing = false;
            edit.setText("Edit puzzle");
            title.setText("Custom puzzle");
            display(original);
            clear();
            status.setText("Custom puzzle saved.");
        }

        setBusy(false);
    }

    // 10. Control GUI state
    private void setBusy(boolean b) {
        busy = b;

        open.setEnabled(!b && !editing);
        run.setEnabled(!b && !editing && original != null);
        batch.setEnabled(!b && !editing);
        reset.setEnabled(!b);
        edit.setEnabled(!b);
        puzzleBox.setEnabled(!b && !editing);
        seqRadio.setEnabled(!b);
        parRadio.setEnabled(!b);

        for (JTextField[] row : cells) {
            for (JTextField f : row) {
                f.setEditable(editing && !b);
                f.setFocusable(editing && !b);
            }
        }
    }

    private void clear() {
        seqResult = parResult = null;
        seqLabel.setText("-- ms");
        parLabel.setText("-- ms");
        speedLabel.setText("-- x");
        seqValid.setText("Valid: --");
        parValid.setText("Valid: --");
        seqValid.setForeground(burgundy);
        parValid.setForeground(burgundy);
    }

    // 11. Validate solution
    private boolean valid(SudokuBoard input, SudokuBoard output) {
        if (output == null || !output.isSolved()) return false;

        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (input.get(r, c) != 0 &&
                        input.get(r, c) != output.get(r, c))
                    return false;

        return true;
    }

    // Store solver results
    private static class Result {
        SudokuBoard board;
        double ms;
        boolean valid;
    }

    // 12. Measure actual solving time
    private Result timed(SudokuSolver solver, SudokuBoard input) {
        Result result = new Result();
        result.board = input.clone();

        long start = System.nanoTime();
        boolean solved = solver.solve(result.board);
        long end = System.nanoTime();

        result.ms = (end - start) / 1_000_000.0;
        result.valid = solved && valid(input, result.board);
        return result;
    }

    private String faster(double seq, double par) {
        if (seq < par) return "Sequential";
        if (seq > par) return "Parallel";
        return "Equal";
    }

    private String speedup(double seq, double par) {
        return par > 0 ? String.format("%.4fx", seq / par) : "N/A";
    }

    // 13. Run selected solver in background
    private void solve() {
        if (original == null || busy || editing) return;

        boolean seq = seqRadio.isSelected();
        SudokuBoard input = original.clone();

        setBusy(true);
        display(input);
        status.setText("Solving...");

        new SwingWorker<Result, Void>() {
            @Override
            protected Result doInBackground() {
                return timed(seq ? sequential : parallel, input);
            }

            @Override
            protected void done() {
                try {
                    finish(get(), seq);
                } catch (Exception ex) {
                    status.setText("Solver failed.");
                    error(ex);
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    // 14. Display solution and performance results
    private void finish(Result result, boolean seq) {
        if (seq) seqResult = result;
        else parResult = result;

        JLabel time = seq ? seqLabel : parLabel;
        JLabel check = seq ? seqValid : parValid;

        time.setText(String.format("%.4f ms", result.ms));
        check.setText("Valid: " + result.valid);
        check.setForeground(result.valid ? green : Color.RED);

        boolean both = seqResult != null && parResult != null
                && seqResult.valid && parResult.valid;

        speedLabel.setText(both
                ? speedup(seqResult.ms, parResult.ms) : "-- x");

        display(result.valid ? result.board : original);

        if (!result.valid)
            status.setText("No valid solution found.");
        else if (both)
            status.setText("Both solvers completed successfully.");
        else
            status.setText("Solved successfully using " +
                    (seq ? "Sequential" : "Parallel"));
    }

    // 15. Batch statistics for one puzzle
    private Object[] testPuzzle(Path file) throws Exception {
        SudokuBoard input = SudokuIO.loadFromFile(file);

        // Warm-up runs
        for (int i = 0; i < WARMUPS; i++) {
            sequential.solve(input.clone());
            parallel.solve(input.clone());
        }

        double s = 0, p = 0;
        boolean sv = true, pv = true, same = true;

        // Measured runs
        for (int i = 0; i < RUNS; i++) {
            Result a, b;

            // Alternate execution order
            if (i % 2 == 0) {
                a = timed(sequential, input);
                b = timed(parallel, input);
            } else {
                b = timed(parallel, input);
                a = timed(sequential, input);
            }

            s += a.ms;
            p += b.ms;
            sv = sv && a.valid;
            pv = pv && b.valid;
            same = same && a.valid && b.valid && a.board.equals(b.board);
        }

        double avgSeq = s / RUNS;
        double avgPar = p / RUNS;
        boolean both = sv && pv;

        return new Object[]{
                file.getFileName(),
                String.format("%.4f", avgSeq),
                String.format("%.4f", avgPar),
                both ? speedup(avgSeq, avgPar) : "N/A",
                sv,
                pv,
                both ? String.valueOf(same) : "N/A",
                both ? faster(avgSeq, avgPar) : "N/A"
        };
    }

    // 16. Display batch statistics
    private void batch() {
        if (busy || editing) return;

        if (files.isEmpty()) {
            status.setText("No puzzle files found.");
            return;
        }

        setBusy(true);
        status.setText("Running batch statistics...");

        new SwingWorker<DefaultTableModel, Void>() {
            @Override
            protected DefaultTableModel doInBackground() throws Exception {
                String[] columns = {
                        "Puzzle", "Seq avg ms", "Par avg ms", "Speedup",
                        "Seq valid", "Par valid", "Same solution", "Faster"
                };

                DefaultTableModel model = new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int r, int c) {
                        return false;
                    }
                };

                for (Path file : files)
                    model.addRow(testPuzzle(file));

                return model;
            }

            @Override
            protected void done() {
                try {
                    JTable table = new JTable(get());
                    JScrollPane scroll = new JScrollPane(table);
                    scroll.setPreferredSize(new Dimension(900, 180));

                    JOptionPane.showMessageDialog(
                            SudokuGUI.this, scroll,
                            "Batch statistics - 10 runs per solver",
                            JOptionPane.PLAIN_MESSAGE);

                    status.setText("Batch completed.");
                } catch (Exception ex) {
                    status.setText("Batch failed.");
                    error(ex);
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    // 17. Error message
    private void error(Exception ex) {
        JOptionPane.showMessageDialog(
                this, ex.toString(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    // 18. Main method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(SudokuGUI::new);
    }
}