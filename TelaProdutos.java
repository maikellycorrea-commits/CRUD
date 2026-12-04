import java.awt.Font;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class TelaProdutos extends JFrame {
    // 1. Componentes da tela
    JLabel lblTitulo = new JLabel("Cadastro de Produtos — Empresa A");
    JLabel lblCodigo = new JLabel("Código:");
    JTextField txtCodigo = new JTextField();
    JLabel lblDescricao = new JLabel("Descrição:");
    JTextField txtDescricao = new JTextField();
    JLabel lblPreco = new JLabel("Preço (R$):");
    JTextField txtPreco = new JTextField();
    JLabel lblEstoque = new JLabel("Estoque:");
    JTextField txtEstoque = new JTextField();
    JButton btnSalvar = new JButton("Salvar");
    JButton btnAlterar = new JButton("Alterar");
    JButton btnExcluir = new JButton("Excluir");
    JButton btnLimpar = new JButton("Limpar");
    // Componentes de pesquisa
    JLabel lblPesquisa = new JLabel("Pesquisar:");
    JTextField txtPesquisa = new JTextField();
    JButton btnPesquisar = new JButton("Pesquisar");
    // A tabela: o modelo guarda os dados, o JTable mostra
    String[] colunas = {"ID", "Código", "Descrição", "Preço", "Estoque"};
 DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
    public boolean isCellEditable(int linha, int coluna) {
   return false; // a tabela é só para consulta
 }
 };
   JTable tabela = new JTable(modelo);
   JScrollPane rolagem = new JScrollPane(tabela);
   ProdutoDAO dao = new ProdutoDAO();
   int idSelecionado = 0; // 0 = nenhum produto selecionado
   // 2. Construtor: monta a tela
     public TelaProdutos() {
   setTitle("Cadastro de Produtos");
   setSize(640, 430);
   setLayout(null);
   setLocationRelativeTo(null);
   setDefaultCloseOperation(EXIT_ON_CLOSE);
    lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
 // setBounds(x, y, largura, altura)
  lblTitulo.setBounds( 20, 15, 590, 25);
  lblCodigo.setBounds( 20, 55, 90, 25);
  txtCodigo.setBounds( 110, 55, 120, 25);
  lblDescricao.setBounds(250, 55, 80, 25);
  txtDescricao.setBounds(330, 55, 270, 25);
  lblPreco.setBounds( 20, 90, 90, 25);
  txtPreco.setBounds( 110, 90, 120, 25);
  lblEstoque.setBounds( 250, 90, 80, 25);
  txtEstoque.setBounds( 330, 90, 120, 25);
  btnSalvar.setBounds( 20, 130, 100, 30);
  btnAlterar.setBounds( 130, 130, 100, 30);
 btnExcluir.setBounds( 240, 130, 100, 30);
  btnLimpar.setBounds( 350, 130, 100, 30);
  lblPesquisa.setBounds(20, 165, 80, 30);
  txtPesquisa.setBounds(100, 165, 250, 30);
  btnPesquisar.setBounds(360, 165, 100, 30);
  rolagem.setBounds( 20, 205, 580, 155);
  add(lblTitulo);
  add(lblCodigo);
  add(txtCodigo);
  add(lblDescricao);
  add(txtDescricao);
  add(lblPreco);
  add(txtPreco);
  add(lblEstoque);
  add(txtEstoque);
  add(btnSalvar);
  add(btnAlterar);
  add(btnExcluir);
  add(btnLimpar);
  add(lblPesquisa);
  add(txtPesquisa);
  add(btnPesquisar);
  add(rolagem);
 // largura de cada coluna da tabela
  tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
  tabela.getColumnModel().getColumn(1).setPreferredWidth(80);
  tabela.getColumnModel().getColumn(2).setPreferredWidth(270);
  tabela.getColumnModel().getColumn(3).setPreferredWidth(80);
  tabela.getColumnModel().getColumn(4).setPreferredWidth(70);
  // 3. Ações
  btnSalvar.addActionListener(e -> salvar());
  btnAlterar.addActionListener(e -> alterar());
  btnExcluir.addActionListener(e -> excluir());
  btnLimpar.addActionListener(e -> limpar());
  btnPesquisar.addActionListener(e -> pesquisar());
  tabela.getSelectionModel().addListSelectionListener(e -> selecionar());
  carregarTabela();
 }
 // 4. Busca os produtos no banco e preenche a tabela
 private void carregarTabela() {
 try {
 modelo.setRowCount(0); // apaga as linhas antigas
 List<Produto> produtos = dao.listar();
 for (Produto p : produtos) {
 modelo.addRow(new Object[] {
 p.getId(), p.getCodigo(), p.getDescricao(),
 String.format("%.2f", p.getPreco()), p.getEstoque()
 });
 }
 } catch (SQLException e) {
 mostrarErro(e);
 }
 }
 // 5. Ao clicar em uma linha, copia os dados para os campos
 private void selecionar() {
 int linha = tabela.getSelectedRow();
 if (linha >= 0) {
 idSelecionado = (int) modelo.getValueAt(linha, 0);
 txtCodigo.setText(modelo.getValueAt(linha, 1).toString());
 txtCodigo.setEditable(false); // o código não muda na alteração
 txtDescricao.setText(modelo.getValueAt(linha, 2).toString());
 txtPreco.setText(modelo.getValueAt(linha, 3).toString());
 txtEstoque.setText(modelo.getValueAt(linha, 4).toString());
 }
 }
// Lê os campos e monta um Produto (devolve null se algo estiver errado)
 private Produto lerCampos() {
 try {
 String codigo = txtCodigo.getText().trim();
 String descricao = txtDescricao.getText().trim();
 double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
 int estoque = Integer.parseInt(txtEstoque.getText().trim());
 if (codigo.isEmpty() || descricao.isEmpty()) {
 JOptionPane.showMessageDialog(this, "Preencha o código e a descrição.");
 return null;
 }
 if (preco < 0 || estoque < 0) {
 JOptionPane.showMessageDialog(this, "Preço e estoque não podem ser negativos.");
 return null;
 }
 return new Produto(idSelecionado, codigo, descricao, preco, estoque);
 } catch (NumberFormatException e) {
 JOptionPane.showMessageDialog(this, "Preço e estoque devem ser números válidos.");
 return null;
 }
 }
 // 6. Ações dos botões
 private void salvar() {
 Produto p = lerCampos();
 if (p == null) {
 return;
 }
 try {
 dao.inserir(p);
 carregarTabela();
 limpar();
 JOptionPane.showMessageDialog(this, "Produto cadastrado!");
 } catch (SQLException e) {
 mostrarErro(e);
 }
 }

 private void alterar() {
 if (idSelecionado == 0) {
 JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
 return;
 }
 Produto p = lerCampos();
 if (p == null) {
 return;
 }
 try {
 if (dao.atualizar(p) > 0) {
 carregarTabela();
 limpar();
 JOptionPane.showMessageDialog(this, "Produto alterado!");
 } else {
 JOptionPane.showMessageDialog(this, "Nenhum produto com o ID " + idSelecionado + ".");
 }
 } catch (SQLException e) {
 mostrarErro(e);
 }
 }

 private void excluir() {
 if (idSelecionado == 0) {
 JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
 return;
 }
 int resposta = JOptionPane.showConfirmDialog(this,
 "Confirma a exclusão deste produto?",
 "Excluir", JOptionPane.YES_NO_OPTION);
 if (resposta == JOptionPane.YES_OPTION) {
 try {
 if (dao.excluir(idSelecionado) > 0) {
 carregarTabela();
 limpar();
 JOptionPane.showMessageDialog(this, "Produto excluído!");
 } else {
 JOptionPane.showMessageDialog(this, "Nenhum produto com o ID " + idSelecionado + ".");
 }
 } catch (SQLException e) {
 mostrarErro(e);
 }
 }
 }

 private void limpar() {
 tabela.clearSelection();
 idSelecionado = 0;
 txtCodigo.setEditable(true);
 txtCodigo.setText("");
 txtDescricao.setText("");
 txtPreco.setText("");
 txtEstoque.setText("");
 txtCodigo.requestFocus();
 }

 private void mostrarErro(SQLException e) {
 JOptionPane.showMessageDialog(this, "Erro no banco de dados: " + e.getMessage(),
 "Erro", JOptionPane.ERROR_MESSAGE);
 }

 private void pesquisar() {
 try {
 modelo.setRowCount(0);
 String trecho = txtPesquisa.getText().trim();
 List<Produto> produtos = dao.buscarPorDescricao(trecho);
 for (Produto p : produtos) {
 modelo.addRow(new Object[] {
 p.getId(), p.getCodigo(), p.getDescricao(),
 String.format("%.2f", p.getPreco()), p.getEstoque()
 });
 }
 } catch (SQLException e) {
 mostrarErro(e);
 }
 }

 public static void main(String[] args) {
 SwingUtilities.invokeLater(() -> new TelaProdutos().setVisible(true));
 }
}