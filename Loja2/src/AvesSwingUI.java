import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * AvesSwingUI.java
 *
 * Interface gráfica em Swing para o sistema de criação de aves.
 * Projetada para ser simples, dinâmica e interativa — substitui o Main console
 * fornecido pelo usuário com janelas, tabelas e diálogos.
 *
 * Observações / pressupostos:
 * - As classes Aves, AvesDAO, Compra e CompraDAO devem existir e expor os métodos usados
 *   em seu Main original (listarTodas, inserir, buscarPorCodigo, atualizarQuantidade,
 *   registrarReceita, calcularQuantidadeTotal, calcularValorTotal, etc.).
 * - Este arquivo é um "front-end"; ele delega persistência e lógica para os DAOs.
 *
 * Como usar:
 * - Compile junto das classes do projeto (Aves, AvesDAO, Compra, CompraDAO).
 * - Execute esta classe (contém main) para abrir a janela.
 *
 * Padrões aplicados:
 * - JTable com AbstractTableModel para atualizar dinamicamente os dados.
 * - SwingWorker para executar operações que possam demorar (sem travar a UI).
 * - Validação de entrada e mensagens de erro/ confirmação.
 * - Layouts limpos e responsivos (BorderLayout + BoxLayout).
 */
public class AvesSwingUI extends JFrame {

    private final AvesDAO avesDAO;
    private final CompraDAO compraDAO;

    private final AvesTableModel tableModel;
    private final JTable table;

    private final JLabel statusLabel;

    public AvesSwingUI(AvesDAO avesDAO, CompraDAO compraDAO) {
        super("Sistema Criador de AVES - Interface Gráfica");
        this.avesDAO = avesDAO;
        this.compraDAO = compraDAO;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Top panel (controls)
        JPanel topPanel = new JPanel();
        topPanel.setBorder(new EmptyBorder(8, 8, 8, 8));
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.X_AXIS));

        JButton btnCadastrar = new JButton("Cadastrar ave");
        JButton btnVender = new JButton("Vender ave");
        JButton btnRegistrarCompra = new JButton("Registrar compra");
        JButton btnResumo = new JButton("Resumo do estoque");
        JButton btnRefresh = new JButton("Atualizar tabela");

        topPanel.add(btnCadastrar);
        topPanel.add(Box.createRigidArea(new Dimension(8, 0)));
        topPanel.add(btnVender);
        topPanel.add(Box.createRigidArea(new Dimension(8, 0)));
        topPanel.add(btnRegistrarCompra);
        topPanel.add(Box.createRigidArea(new Dimension(8, 0)));
        topPanel.add(btnResumo);
        topPanel.add(Box.createHorizontalGlue());
        topPanel.add(btnRefresh);

        // Table
        tableModel = new AvesTableModel();
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);

        // Status bar
        statusLabel = new JLabel("Pronto.");
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(new EmptyBorder(6, 8, 6, 8));
        statusPanel.add(statusLabel, BorderLayout.WEST);

        // Layout
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(topPanel, BorderLayout.NORTH);
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(statusPanel, BorderLayout.SOUTH);

        // Actions
        btnCadastrar.addActionListener(e -> abrirCadastroDialog());
        btnVender.addActionListener(e -> abrirVendaDialog());
        btnRegistrarCompra.addActionListener(e -> abrirRegistrarCompraDialog());
        btnResumo.addActionListener(e -> mostrarResumo());
        btnRefresh.addActionListener(e -> carregarAves());

        // carrega dados iniciais
        carregarAves();
    }

    // --------------------------------------------------
    // UI actions
    // --------------------------------------------------
    private void abrirCadastroDialog() {
        JDialog dialog = new JDialog(this, "Cadastrar nova ave", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(420, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField nomeField = new JTextField();
        JTextField maturidadeField = new JTextField();
        JTextField precoField = new JTextField();
        JTextField qtdField = new JTextField();

        panel.add(new JLabel("Nome:"));
        panel.add(nomeField);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(new JLabel("Maturidade:"));
        panel.add(maturidadeField);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(new JLabel("Preço (R$):"));
        panel.add(precoField);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(new JLabel("Quantidade:"));
        panel.add(qtdField);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel btnPanel = new JPanel();
        JButton btnSalvar = new JButton("Salvar");
        JButton btnCancelar = new JButton("Cancelar");
        btnPanel.add(btnSalvar);
        btnPanel.add(btnCancelar);

        panel.add(btnPanel);
        dialog.add(panel);

        btnCancelar.addActionListener(ev -> dialog.dispose());

        btnSalvar.addActionListener(ev -> {
            String nome = nomeField.getText().trim();
            String maturidade = maturidadeField.getText().trim();
            String precoTxt = precoField.getText().trim();
            String qtdTxt = qtdField.getText().trim();

            // validação simples
            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Informe o nome da ave.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double preco;
            int qtd;
            try {
                preco = Double.parseDouble(precoTxt.replace(',', '.'));
                qtd = Integer.parseInt(qtdTxt);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Preço ou quantidade inválidos.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Aves nova = new Aves(0, nome, maturidade, preco, qtd);

            // operação em background
            setStatus("Cadastrando ave...");
            new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() {
                    return avesDAO.inserir(nova);
                }

                @Override
                protected void done() {
                    try {
                        int codigo = get();
                        if (codigo > 0) {
                            JOptionPane.showMessageDialog(dialog, "Ave cadastrada! Código: " + codigo);
                            carregarAves();
                            dialog.dispose();
                            setStatus("Ave cadastrada com sucesso.");
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Erro ao cadastrar ave.", "Erro", JOptionPane.ERROR_MESSAGE);
                            setStatus("Erro ao cadastrar ave.");
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(dialog, "Erro ao cadastrar ave: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                        setStatus("Erro: " + ex.getMessage());
                    }
                }
            }.execute();
        });

        dialog.setVisible(true);
    }

    private void abrirVendaDialog() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma ave na tabela para vender.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // converter índice considerando sorter
        int modelRow = table.convertRowIndexToModel(selectedRow);
        Aves a = tableModel.getAvesAt(modelRow);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        panel.add(new JLabel("Vendendo: " + a.getNome()));
        panel.add(new JLabel("Preço unitário: R$ " + String.format("%.2f", a.getPreco())));
        panel.add(new JLabel("Estoque disponível: " + a.getQuantidade()));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        JTextField qtdField = new JTextField();
        panel.add(new JLabel("Quantidade a vender:"));
        panel.add(qtdField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Confirmar venda", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) return;

        int qtd;
        try {
            qtd = Integer.parseInt(qtdField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (qtd <= 0 || qtd > a.getQuantidade()) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida ou insuficiente.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double total = qtd * a.getPreco();
        int novoEstoque = a.getQuantidade() - qtd;

        setStatus("Processando venda...");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                boolean ok = avesDAO.atualizarQuantidade(a.getCodigo(), novoEstoque);
                if (!ok) return false;
                avesDAO.registrarReceita(a.getCodigo(), qtd, total);
                return true;
            }

            @Override
            protected void done() {
                try {
                    boolean sucesso = get();
                    if (sucesso) {
                        JOptionPane.showMessageDialog(AvesSwingUI.this, "Venda realizada! Total: R$ " + String.format("%.2f", total));
                        carregarAves();
                        setStatus("Venda realizada: R$ " + String.format("%.2f", total));
                    } else {
                        JOptionPane.showMessageDialog(AvesSwingUI.this, "Erro ao processar venda.", "Erro", JOptionPane.ERROR_MESSAGE);
                        setStatus("Erro ao processar venda.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(AvesSwingUI.this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                    setStatus("Erro: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void abrirRegistrarCompraDialog() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JTextField desCodigoField = new JTextField();
        JTextField aveCodigoField = new JTextField();

        panel.add(new JLabel("Código da despesa (DES_CODIGO):"));
        panel.add(desCodigoField);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(new JLabel("Código da ave (AVE_CODIGO):"));
        panel.add(aveCodigoField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Registrar compra", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) return;

        int desCodigo;
        int aveCodigo;
        try {
            desCodigo = Integer.parseInt(desCodigoField.getText().trim());
            aveCodigo = Integer.parseInt(aveCodigoField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Códigos inválidos.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Compra compra = new Compra(desCodigo, aveCodigo);

        setStatus("Registrando compra...");
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                return compraDAO.inserir(compra);
            }

            @Override
            protected void done() {
                try {
                    int id = get();
                    if (id > 0) {
                        JOptionPane.showMessageDialog(AvesSwingUI.this, "Compra registrada! Código: " + id);
                        setStatus("Compra registrada: " + id);
                    } else {
                        JOptionPane.showMessageDialog(AvesSwingUI.this, "Erro ao registrar compra.", "Erro", JOptionPane.ERROR_MESSAGE);
                        setStatus("Erro ao registrar compra.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(AvesSwingUI.this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                    setStatus("Erro: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void mostrarResumo() {
        setStatus("Calculando resumo...");
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                int totalQtde = avesDAO.calcularQuantidadeTotal();
                double totalValor = avesDAO.calcularValorTotal();
                return new Object[]{totalQtde, totalValor};
            }

            @Override
            protected void done() {
                try {
                    Object[] res = get();
                    int qt = (int) res[0];
                    double val = (double) res[1];
                    JOptionPane.showMessageDialog(AvesSwingUI.this,
                            "Quantidade total de aves: " + qt + "\nValor total em aves: R$ " + String.format("%.2f", val),
                            "Resumo do estoque",
                            JOptionPane.INFORMATION_MESSAGE);
                    setStatus("Resumo exibido.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(AvesSwingUI.this, "Erro ao calcular resumo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                    setStatus("Erro: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // Carrega aves do DAO e atualiza a tabela (em background para não travar UI)
    private void carregarAves() {
        setStatus("Carregando aves...");
        new SwingWorker<List<Aves>, Void>() {
            @Override
            protected List<Aves> doInBackground() {
                return avesDAO.listarTodas();
            }

            @Override
            protected void done() {
                try {
                    List<Aves> lista = get();
                    tableModel.setAves(lista);
                    setStatus("Aves carregadas: " + lista.size());
                } catch (Exception ex) {
                    ex.printStackTrace();
                    setStatus("Erro ao carregar aves: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    // --------------------------------------------------
    // Table model
    // --------------------------------------------------
    private class AvesTableModel extends AbstractTableModel {
        private final String[] columns = {"Código", "Nome", "Maturidade", "Preço (R$)", "Quantidade"};
        private java.util.List<Aves> dados = new java.util.ArrayList<>();

        public void setAves(java.util.List<Aves> lista) {
            this.dados = lista;
            fireTableDataChanged();
        }

        public Aves getAvesAt(int row) {
            return dados.get(row);
        }

        @Override
        public int getRowCount() {
            return dados.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Aves a = dados.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return a.getCodigo();
                case 1:
                    return a.getNome();
                case 2:
                    return a.getMaturidade();
                case 3:
                    return String.format("%.2f", a.getPreco());
                case 4:
                    return a.getQuantidade();
                default:
                    return "";
            }
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0:
                case 4:
                    return Integer.class;
                case 3:
                    return String.class;
                default:
                    return String.class;
            }
        }
    }

    // --------------------------------------------------
    // Main
    // --------------------------------------------------
    public static void main(String[] args) {
        // cria instâncias dos DAOs — assumir construtores padrão
        AvesDAO avesDAO = new AvesDAO();
        CompraDAO compraDAO = new CompraDAO();

        // set look and feel do sistema (opcional)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            AvesSwingUI ui = new AvesSwingUI(avesDAO, compraDAO);
            ui.setVisible(true);
        });
    }
}
