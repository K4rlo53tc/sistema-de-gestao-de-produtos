const formLogin = document.getElementById("form-login");
const campoUsername = document.getElementById("username");
const campoPassword = document.getElementById("password");
const btnRegistar = document.getElementById("btn-registar");
const mensagem = document.getElementById("mensagem");

// Se já tem sessão, vai direito à aplicação
if (localStorage.getItem("token")) {
    window.location.href = "/";
}

function mostrarMensagem(texto, tipo) {
    mensagem.className = tipo;
    mensagem.textContent = texto;
}

// Os erros chegam como { erro: "..." } (401/409) ou { campo: "mensagem" } (400)
async function lerErro(resposta) {
    try {
        const corpo = await resposta.json();
        if (corpo.erro) return corpo.erro;
        return Object.values(corpo).join(" ");
    } catch (e) {
        return "Erro inesperado (código " + resposta.status + ").";
    }
}

function credenciais() {
    return {
        username: campoUsername.value.trim(),
        password: campoPassword.value
    };
}

async function entrar() {
    const resposta = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(credenciais())
    });

    if (!resposta.ok) {
        mostrarMensagem(await lerErro(resposta), "erro");
        return;
    }

    const dados = await resposta.json();
    localStorage.setItem("token", dados.token);
    window.location.href = "/";
}

async function registar() {
    const resposta = await fetch("/api/auth/registar", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(credenciais())
    });

    if (!resposta.ok) {
        mostrarMensagem(await lerErro(resposta), "erro");
        return;
    }

    mostrarMensagem("Conta criada. A entrar...", "sucesso");
    await entrar();
}

formLogin.addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        await entrar();
    } catch (e) {
        mostrarMensagem("Não foi possível ligar ao servidor.", "erro");
    }
});

btnRegistar.addEventListener("click", async () => {
    try {
        await registar();
    } catch (e) {
        mostrarMensagem("Não foi possível ligar ao servidor.", "erro");
    }
});