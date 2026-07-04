const modal = document.querySelector("#miModal");
const tituloModal = document.querySelector("#modalTitulo");
const cuerpoModal = document.querySelector("#modalEventos");
const calendario = document.querySelector("#principal");
const btnCerrar = document.querySelector("#btnCerrar");
const mes = document.querySelector("#mes");
const botones = document.querySelector(".botones");
let mesactual = 1;


const eventosDelMes1 = {
    1: {titulo:"Viernes 1 de Abril", eventos:"Lanzamiento de Sueño"},
    2: {titulo:"Sábado 2 de Mayo", eventos:""},
    3: {titulo:"", eventos:""},
    4: {titulo:"", eventos:""},
    5: {titulo:"", eventos:""},
    6: {titulo:"", eventos:""}
}

const eventosDelMes2 = {
    1: {titulo:"Viernes 1 de Mayo", eventos:"Lanzamiento de Sueño"},
    2: {titulo:"Sábado 2 de Mayo", eventos:""},
    3: {titulo:"", eventos:""},
    4: {titulo:"", eventos:""},
    5: {titulo:"", eventos:""},
    6: {titulo:"", eventos:""}
}

const meses = {
    1: {mes: "ABRIL", events: eventosDelMes1},
    2: {mes: "MAYO", events: eventosDelMes2}
}

function actualizarMes() {
    botones.innerHTML = "";
    calendario.innerHTML = "";
    mes.textContent = meses[mesactual].mes;
    let desfase = 0;
    if(mesactual===1){
        desfase = 2;
        const moveboton = document.createElement("button");
        moveboton.textContent = ">";
        botones.appendChild(moveboton);
        moveboton.addEventListener("click", () => {
            mesactual++;
            actualizarMes();
        })
    } else if(mesactual===2){
        desfase = 4;
        const moveboton = document.createElement("button");
        moveboton.textContent = "<";
        botones.appendChild(moveboton);
        moveboton.addEventListener("click", () => {
            mesactual--;
            actualizarMes();
        })
    }
    for (let j = 0; j<desfase; j++) {
        const spacer = document.createElement("div");
        spacer.classList.add("dia-vacio");
        calendario.appendChild(spacer);
    }    
    for (let i = 1; i<31; i++) {
        const boton = document.createElement("button"); 
        boton.textContent = i;
        boton.classList.add("btndia");
        
        boton.addEventListener("click", () => {
            const info = meses[mesactual].events[i] || {titulo: `Día ${i}`, eventos:"No hay eventos para este día :("};
            tituloModal.textContent = info.titulo;
            cuerpoModal.textContent = info.eventos;
            modal.showModal();
        });
        
        calendario.appendChild(boton);
    }

}

btnCerrar.addEventListener("click", () => {
  modal.close();
});


actualizarMes();