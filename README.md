# 🏥 Clínica System - Sistema de Gestão de Clínica

Projeto completo de **gestão de clínica** com **Pacientes**, **Médicos**, **Consultas** e **Autenticação**.

**Desenvolvido em:** Java 11+ | **Interface:** Swing GUI | **Base de Dados:** SQLite

---

## 🚀 Início Rápido (30 segundos)

### ⭐ Forma Mais Fácil:
```bash
Double-click em: START.bat
```

### Ou execute diretamente:
```bash
Double-click em: run-gui.bat
```

### Login com:
- Utilizador: `admin`
- Senha: `admin`

---

## 📚 Documentação - Onde Começar?

| Leia isto... | Se quer... |
|--------------|-----------|
| **[README.FIRST.md](README.FIRST.md)** ⭐ | Começar em 30 segundos |
| **[START.bat](START.bat)** | Menu interativo de tudo |
| **[RELATORIO.md](RELATORIO.md)** | Relatório técnico completo |
| **[COMO_EXECUTAR.md](COMO_EXECUTAR.md)** | Instruções detalhadas |
| **[FAQ.md](FAQ.md)** | Respostas a dúvidas |
| **[ESTRUTURA.md](ESTRUTURA.md)** | Entender a organização |
| **[GUIA_CONCEITOS.md](GUIA_CONCEITOS.md)** | Aprender POO, CRUD, BD, Swing |
| **[CONTROLO.html](CONTROLO.html)** | Painel de controlo visual |
| **[FICHEIROS.md](FICHEIROS.md)** | O que é cada ficheiro |

---

## 🎯 Formas de Executar

| Opção | Como | Resultado |
|-------|------|-----------|
| **Gráfica (Recomendado)** | Double-click `run-gui.bat` | Abre interface amigável |
| **Terminal** | Double-click `run-console.bat` | Abre menu de texto |
| **Menu Interativo** | Double-click `START.bat` | Menu com várias opções |
| **Executável VBS** | Double-click `ClinicSystem.vbs` | Executa sem mostrar console |
| **Primeira Vez** | Double-click `SETUP.bat` | Instala Java e compila |

---

## 🔐 Utilizadores Padrão

```
admin  / admin   → Administrador (acesso total)
recep  / recep   → Recepcionista (pacientes + agendamentos)
med    / med     → Médico (consultar agenda)
```

---

## ✨ Funcionalidades Implementadas

### 👥 Pacientes
- ✅ Adicionar paciente (formulário)
- ✅ Editar dados (nome, idade, telefone, endereço)
- ✅ Remover paciente
- ✅ Pesquisar paciente
- ✅ Listar todos em tabela

### 👨‍⚕️ Médicos
- ✅ Adicionar médico (nome, especialidade)
- ✅ Editar dados
- ✅ Remover médico
- ✅ Pesquisar médico
- ✅ Listar todos em tabela

### 📅 Agendamento
- ✅ Marcar consulta (paciente + médico + data/hora)
- ✅ Cancelar consulta
- ✅ Reagendar consulta
- ✅ Ver agenda completa
- ✅ Registar diagnóstico e receita

### 🔒 Segurança
- ✅ Sistema de login com autenticação
- ✅ 3 perfis com permissões diferentes
- ✅ Logout seguro
- ✅ Persistência de utilizadores

### 💾 Persistência
- ✅ Base de dados SQLite (ficheiro único)
- ✅ Tabelas auto-criadas
- ✅ Dados guardados em `C:\Users\[SeuUsuario]\clinic.db`

---

## 🛠️ Tecnologias

- **Java 11+** - Linguagem principal
- **Swing** - Interface gráfica nativa Java
- **SQLite** - Base de dados leve e rápida
- **JDBC** - Acesso a base de dados
- **Maven** - Build e gestão de dependências

---

## 📦 Ficheiros Principais

```
Projecto Java/
├── START.bat                 ← Menu principal (comece aqui!)
├── run-gui.bat               ← Executar versão gráfica
├── run-console.bat           ← Executar modo terminal
├── SETUP.bat                 ← Instalar/Compilar
├── build.bat                 ← Recompilar código
│
├── README.FIRST.md           ← Guia rápido (2 min)
├── RELATORIO.md              ← Relatório técnico (45 min)
├── COMO_EXECUTAR.md          ← Instruções detalhadas (15 min)
├── ESTRUTURA.md              ← Organização do código (20 min)
├── GUIA_CONCEITOS.md         ← Conceitos POO/CRUD/BD (30 min)
├── FAQ.md                    ← Perguntas frequentes
├── FICHEIROS.md              ← O que é cada ficheiro
├── INDICE.md                 ← Índice completo
│
├── CONTROLO.html             ← Painel de controlo visual
├── ClinicSystem.vbs          ← Wrapper VBS executável
├── CREATE-EXE.bat            ← Gerar executável .exe
├── CONVERT-PDF.bat           ← Converter docs para PDF
│
├── pom.xml                   ← Configuração Maven
├── src/                      ← Código Java comentado em português
│   ├── clinic/model/         ← Classes de dados
│   ├── clinic/service/       ← Serviços (BD, Autenticação)
│   ├── clinic/ui/            ← Interface Swing
│   └── clinic/Main.java      ← Entrada console
│
└── target/                   ← Ficheiros compilados (criado por Maven)
    └── clinic-system-1.0.jar ← Executável JAR
```

---

## 📝 Checklist Rápido

- [ ] Executar `START.bat` ou `run-gui.bat`
- [ ] Login com `admin` / `admin`
- [ ] Adicionar paciente de teste
- [ ] Adicionar médico de teste
- [ ] Agendar consulta
- [ ] Ler `RELATORIO.md` (relatório técnico)
- [ ] Ler `COMO_EXECUTAR.md` (se quer compilar)
- [ ] Testar logout/login
- [ ] Entregar ficheiros `src/` + documentação

---

## 💾 Dados

Os dados são guardados automaticamente em:
```
C:\Users\[SeuUsuario]\clinic.db       ← Base de dados
C:\Users\[SeuUsuario]\users.dat       ← Utilizadores
```

Não precisa fazer nada especial - é automático na primeira execução!

---

## ❓ Precisa de Ajuda?

1. **Não consigo executar:** Leia [README.FIRST.md](README.FIRST.md)
2. **Como compilar/instalar:** Leia [COMO_EXECUTAR.md](COMO_EXECUTAR.md)
3. **Tenho uma dúvida:** Procure em [FAQ.md](FAQ.md)
4. **Quero entender o código:** Leia [GUIA_CONCEITOS.md](GUIA_CONCEITOS.md)
5. **Preciso de relatório:** Leia [RELATORIO.md](RELATORIO.md)
6. **Menu interativo:** Execute `START.bat`

---

## 🎓 Características Educacionais

✅ **Código comentado em português** - Fácil compreensão
✅ **Padrão de camadas bem estruturado** - Model → Service → UI
✅ **POO aplicado** - Encapsulamento, herança, polimorfismo
✅ **CRUD completo** - Create, Read, Update, Delete
✅ **Base de dados real** - SQLite + JDBC
✅ **Interface profissional** - Swing com diálogos GridBagLayout
✅ **Documentação abrangente** - 8 ficheiros markdown + código comentado

---

## 📞 Contacto e Suporte

- 📖 **Documentação:** 8 ficheiros markdown incluídos
- 💬 **FAQ:** [FAQ.md](FAQ.md) tem 15+ respostas
- 🤝 **Menu Interativo:** Execute `START.bat`
- 📋 **Painel Web:** Abra `CONTROLO.html`

---

## ✅ Status do Projeto

| Aspecto | Status |
|---------|--------|
| Funcionalidades | ✅ 100% implementado |
| Código | ✅ Comentado em português |
| Testes | ✅ Funcionais |
| Documentação | ✅ 8 ficheiros completos |
| Interface | ✅ GUI profissional com Swing |
| Persistência | ✅ SQLite operacional |
| Execução | ✅ Windows .bat + VBS + JAR |
| Pronto para entregar | ✅ SIM |

---

**Versão:** 1.0 | **Data:** 15 Junho 2026 | **Status:** ✅ COMPLETO
