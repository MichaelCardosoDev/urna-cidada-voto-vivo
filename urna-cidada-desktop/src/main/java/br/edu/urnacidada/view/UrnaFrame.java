package br.edu.urnacidada.view;

import br.edu.urnacidada.client.ApiClient;
import br.edu.urnacidada.controller.VotacaoController;
import br.edu.urnacidada.domain.*;
import br.edu.urnacidada.audio.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

public final class UrnaFrame extends JFrame {
    private final ApiClient api;
    private VotacaoController controller;
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = Tema.painel();
    private final JLabel status = new JLabel("Backend Java necessário para iniciar. Registro somente após confirmação.");
    private final JLabel cargo = new JLabel(), numero = new JLabel(), candidato = new JLabel(), partido = new JLabel(), previa = new JLabel();
    private final JLabel avatar = new JLabel(new AvatarIcon());
    private final JLabel fimStatus = new JLabel();
    private final JLabel rodape = new JLabel();
    private final JTextArea catalogo = new JTextArea();
    private final JButton iniciar = Tema.botao("INICIAR VOTAÇÃO", Tema.VERDE);
    private final JButton confirma = Tema.botao("CONFIRMA", Tema.VERDE), branco = Tema.botao("BRANCO", Tema.BRANCO), corrige = Tema.botao("CORRIGE", Tema.LARANJA);
    private final JButton retry = Tema.botao("TENTAR REGISTRO NOVAMENTE", Tema.AZUL), nova = Tema.botao("NOVA SIMULAÇÃO", Tema.VERDE);
    private final java.util.Map<String, JButton> buttons = new java.util.HashMap<>();
    private boolean enviando;
    private final FinalizacaoSonora somFinalizacao;

    public UrnaFrame(ApiClient api) {
        this(api, SomFinalizacao::tocar);
    }
    public UrnaFrame(ApiClient api, Runnable reproduzirSom) {
        super("URNA CIDADÃ — UNIJORGE"); this.api = api;
        somFinalizacao = new FinalizacaoSonora(reproduzirSom);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); setMinimumSize(new Dimension(940, 700)); setSize(1100, 780); setLocationRelativeTo(null);
        pages.setLayout(cards);
        pages.add(inicio(), "inicio"); pages.add(votacao(), "votar"); pages.add(finalizacao(), "fim"); pages.add(educacao(), "educacao");
        add(pages, BorderLayout.CENTER);
        JLabel disclaimer = new JLabel("Projeto acadêmico apartidário • Candidatos fictícios • Sem vínculo com a Justiça Eleitoral", SwingConstants.CENTER);
        disclaimer.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8)); add(disclaimer, BorderLayout.SOUTH);
        iniciar.addActionListener(e -> carregar()); branco.addActionListener(e -> { if (controller != null) { controller.branco(); atualizar(); } });
        corrige.addActionListener(e -> { if (controller != null) { controller.corrigir(); atualizar(); } });
        confirma.addActionListener(e -> confirmar()); retry.addActionListener(e -> enviar());
        nova.addActionListener(e -> { if (controller != null && !enviando) { controller.novaSimulacao(); atualizar(); cards.show(pages, "votar"); } });
        buttons.put("INICIAR", iniciar); buttons.put("BRANCO", branco); buttons.put("CORRIGE", corrige); buttons.put("CONFIRMA", confirma); buttons.put("NOVA", nova); buttons.put("RETRY", retry);
        for (int d = 0; d <= 9; d++) {
            String s = String.valueOf(d);
            pages.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(s.charAt(0)), "digito" + s);
            pages.getActionMap().put("digito" + s, new AbstractAction() { public void actionPerformed(ActionEvent e) { digitar(s); } });
        }
        bind(KeyEvent.VK_ENTER, "confirmar", this::confirmar); bind(KeyEvent.VK_BACK_SPACE, "corrigir", () -> corrige.doClick());
    }
    private void bind(int key, String name, Runnable action) {
        pages.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), name);
        pages.getActionMap().put(name, new AbstractAction() { public void actionPerformed(ActionEvent e) { action.run(); } });
    }
    private JPanel vertical() { JPanel p = Tema.painel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36)); return p; }
    private JLabel titulo(String text, int size) { JLabel l = new JLabel(text); l.setFont(new Font("SansSerif", Font.BOLD, size)); l.setForeground(Tema.AZUL); return l; }
    private JPanel inicio() {
        JPanel p = vertical(); p.add(titulo("URNA CIDADÃ", 42)); p.add(Box.createVerticalStrut(12));
        p.add(titulo("Simulador Educativo de Votação Eletrônica", 24)); p.add(Box.createVerticalStrut(20));
        p.add(new JLabel("UNIJORGE • Engenharia de Software • Programação Orientada a Objetos"));
        p.add(Box.createVerticalStrut(28)); p.add(new JLabel("Aprenda sobre votação, cidadania e verificação de informações, sem escolhas partidárias reais."));
        p.add(Box.createVerticalStrut(36)); p.add(iniciar); p.add(Box.createVerticalStrut(16));
        JButton sobre = Tema.botao("SOBRE O PROJETO", Tema.AZUL); sobre.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "URNA CIDADÃ — Projeto acadêmico de POO da UNIJORGE.\nJava 21, Swing, Spring Boot e Firebase Cloud Firestore.\nO domínio Java demonstra encapsulamento, herança, polimorfismo e abstração.\nSimulação educativa, sem valor eleitoral e sem vínculo com a Justiça Eleitoral.", "Sobre o projeto", JOptionPane.INFORMATION_MESSAGE));
        p.add(sobre); p.add(Box.createVerticalStrut(16)); JButton educar = Tema.botao("EDUCAÇÃO DIGITAL", Tema.AZUL); educar.addActionListener(e -> cards.show(pages, "educacao")); p.add(educar);
        p.add(Box.createVerticalStrut(30)); p.add(status); return p;
    }
    private JPanel votacao() {
        JPanel p = Tema.painel(); p.setLayout(new BorderLayout(24, 20)); p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JPanel display = vertical(); display.setBackground(Tema.BRANCO); display.add(new JLabel("SEU VOTO PARA"));
        cargo.setFont(new Font("SansSerif", Font.BOLD, 26)); display.add(cargo); display.add(Box.createVerticalStrut(20));
        numero.setFont(new Font("Monospaced", Font.BOLD, 38)); display.add(numero); display.add(Box.createVerticalStrut(16)); display.add(avatar);
        display.add(candidato); display.add(partido); display.add(Box.createVerticalStrut(20)); display.add(previa);
        display.add(Box.createVerticalStrut(20)); display.add(rodape);
        JPanel teclado = Tema.painel(); teclado.setLayout(new BorderLayout(8, 12)); JPanel digits = new JPanel(new GridLayout(4, 3, 8, 8));
        for (int i = 1; i <= 12; i++) {
            if (i == 10 || i == 12) { digits.add(new JLabel()); continue; }
            String d = i == 11 ? "0" : String.valueOf(i); JButton b = Tema.botao(d, Tema.AZUL); b.setFont(new Font("Monospaced", Font.BOLD, 28)); buttons.put(d, b); b.addActionListener(e -> digitar(d)); digits.add(b);
        }
        teclado.add(digits, BorderLayout.CENTER); JPanel actions = new JPanel(new GridLayout(1, 3, 8, 0)); actions.add(branco); actions.add(corrige); actions.add(confirma); teclado.add(actions, BorderLayout.SOUTH);
        JPanel upper = new JPanel(new GridLayout(1, 2, 20, 0)); upper.add(display); upper.add(teclado); p.add(upper, BorderLayout.CENTER);
        catalogo.setEditable(false); catalogo.setFont(new Font("SansSerif", Font.PLAIN, 15)); catalogo.setRows(5); catalogo.setLineWrap(true); catalogo.setWrapStyleWord(true); p.add(new JScrollPane(catalogo), BorderLayout.SOUTH); return p;
    }
    private JPanel finalizacao() {
        JPanel p = vertical(); p.add(titulo("FIM", 72)); p.add(Box.createVerticalStrut(16)); p.add(titulo("Sua votação educativa foi concluída com sucesso!", 24));
        p.add(Box.createVerticalStrut(24)); p.add(fimStatus); p.add(Box.createVerticalStrut(24)); p.add(retry); p.add(Box.createVerticalStrut(16)); p.add(nova);
        p.add(Box.createVerticalStrut(16)); JButton home = Tema.botao("PÁGINA INICIAL", Tema.AZUL); home.addActionListener(e -> { if (!enviando) cards.show(pages, "inicio"); }); p.add(home); return p;
    }
    private JPanel educacao() {
        JPanel p = vertical(); p.add(titulo("EDUCAÇÃO DIGITAL", 30));
        JTextArea text = new JTextArea("O QUE É UMA ELEIÇÃO?\nÉ uma forma de escolher representantes por meio do voto. Participar exige informação e respeito às diferenças.\n\nCOMO FUNCIONA A URNA?\nNesta simulação, digite o número, confira o candidato e confirme. Primeiro Deputado Federal (4 dígitos), depois Presidente (2). A urna real é um equipamento específico; este projeto não reproduz sua segurança. Os dois primeiros números do Deputado são o número do partido; o número do Presidente é o próprio número do partido.\n\nVÁLIDO, LEGENDA, BRANCO E NULO\nVálido: número de candidato cadastrado. Legenda (só Deputado): digitar apenas os dois números do partido, ou um número de candidato errado de partido existente; o voto vai para o partido e também é válido. Branco: opção BRANCO, sem escolher candidato. Nulo: número que não corresponde a candidato nem a partido. Branco e nulo não são votos válidos e não são transferidos para quem está vencendo.\n\nFAKE NEWS\nSão informações falsas ou enganosas apresentadas como verdade. Podem manipular decisões e prejudicar pessoas.\n\nDEEPFAKES E IA\nImagem, áudio ou vídeo podem ser gerados ou alterados por inteligência artificial para imitar pessoas. Aparência convincente não prova autenticidade; IA também tem usos legítimos.\n\nANTES DE COMPARTILHAR\nConfira autor, fonte, data e contexto. Leia além da manchete, compare veículos confiáveis e procure a publicação original e agências de checagem. Desconfie de urgência e promessas exageradas. Se não puder verificar, não compartilhe. Para regras eleitorais reais, consulte o TSE.");
        text.setEditable(false); text.setLineWrap(true); text.setWrapStyleWord(true); text.setMargin(new Insets(16, 16, 16, 16)); p.add(Box.createVerticalStrut(20)); p.add(new JScrollPane(text));
        JButton voltar = Tema.botao("VOLTAR", Tema.AZUL); voltar.addActionListener(e -> cards.show(pages, "inicio")); p.add(Box.createVerticalStrut(12)); p.add(voltar); return p;
    }
    private void carregar() {
        if (!iniciar.isEnabled() || enviando) return;
        iniciar.setEnabled(false); status.setText("Consultando o backend Java…");
        new SwingWorker<Eleicao, Void>() {
            protected Eleicao doInBackground() throws Exception { return api.carregarEleicao(); }
            protected void done() {
                try { controller = new VotacaoController(get()); atualizar(); cards.show(pages, "votar"); status.setText("Catálogo recebido do backend Java."); }
                catch (Exception e) { status.setText("Não foi possível iniciar. Ligue o backend e tente novamente."); }
                finally { iniciar.setEnabled(true); }
            }
        }.execute();
    }
    private void digitar(String d) { if (controller != null && !enviando) { controller.digitar(d); atualizar(); } }
    private void confirmar() {
        if (controller == null || enviando || !controller.confirmar()) return;
        if (controller.urna().getEstado().fase() == UrnaEletronica.Fase.FIM) { cards.show(pages, "fim"); enviar(); } else atualizar();
    }
    private void atualizar() {
        if (controller == null) return;
        var u = controller.urna(); var c = u.cargoAtual(); if (c.isEmpty()) return;
        cargo.setText(c.get().getNome()); String n = u.getEstado().digitado(); numero.setText(n + "_".repeat(c.get().getDigitos() - n.length()));
        var pre = u.previa(); candidato.setText(pre.candidato().map(x -> "Nome: " + x.getNome()).orElse("Nome: —")); partido.setText(pre.partido().map(x -> "Partido: " + x.sigla() + " (" + x.numero() + ") — " + x.nome()).orElse("Partido: —"));
        boolean numeroCompleto = n.length() == c.get().getDigitos();
        avatar.setVisible(pre.candidato().isPresent()); previa.setText(switch (pre.tipo()) {
            case BRANCO -> "VOTO EM BRANCO";
            case NULO -> "NÚMERO ERRADO — VOTO NULO";
            case LEGENDA -> numeroCompleto ? "NÚMERO ERRADO — VOTO DE LEGENDA (vai para o partido)" : "VOTO DE LEGENDA — CONFIRMA vota só no partido";
            case VALIDO -> "Candidato fictício identificado";
            case INCOMPLETO -> pre.partido().isPresent() ? "Continue digitando o número do candidato" : "Continue digitando";
            default -> "Digite o número ou escolha BRANCO"; });
        rodape.setText(u.podeConfirmar() ? "<html>Aperte a tecla:<br>CONFIRMA para CONFIRMAR este voto<br>CORRIGE para REINICIAR este voto</html>" : " ");
        confirma.setEnabled(u.podeConfirmar()); branco.setEnabled(n.isEmpty());
        catalogo.setText("CANDIDATOS FICTÍCIOS — " + c.get().getNome() + "\n" + String.join("\n", c.get().listarCandidatos().stream().map(x -> x.getNumero() + " • " + x.getNome() + " • " + x.getSiglaPartido()).toList())
                + (c.get().aceitaVotoLegenda() ? "\nPARTIDOS (voto de legenda): " + String.join(", ", c.get().listarPartidos().stream().map(x -> x.numero() + " " + x.sigla()).toList()) : ""));
    }
    private void enviar() {
        if (controller == null || enviando) return;
        String cedulaEnvio = controller.idCedula();
        enviando = true; retry.setEnabled(false); nova.setEnabled(false); iniciar.setEnabled(false); fimStatus.setText("Simulação concluída localmente. Aguardando confirmação do registro…");
        new SwingWorker<ApiClient.Recibo, Void>() {
            protected ApiClient.Recibo doInBackground() throws Exception { return controller.enviar(api); }
            protected void done() {
                try { var r = get(); fimStatus.setText(r.nuvem() ? "Registro confirmado no Firebase Cloud Firestore." : "Registro confirmado no EMULADOR — ambiente de testes, não nuvem real."); retry.setVisible(false);
                    somFinalizacao.confirmar(cedulaEnvio, controller.urna().getEstado().fase() == UrnaEletronica.Fase.FIM, r.ok());
                }
                catch (Exception e) { fimStatus.setText("Simulação concluída localmente; registro pendente ou falhou. Tente novamente."); retry.setVisible(true); }
                finally { enviando = false; retry.setEnabled(true); nova.setEnabled(true); iniciar.setEnabled(true); }
            }
        }.execute();
    }
    // Acesso observável para testes funcionais; não expõe nem altera regras de votação.
    public JButton botao(String name) { return buttons.get(name); }
    public VotacaoController controller() { return controller; }
    public String mensagemRegistro() { return fimStatus.getText(); }
}