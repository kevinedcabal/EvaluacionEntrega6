
var map = L.map('map').setView([6.25028, -75.5675], 13);
L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(map);
var layerGroup = L.layerGroup().addTo(map);

function cargarMapa() {
    fetch('/api/ruta')
        .then(res => res.json())
        .then(data => {
            layerGroup.clearLayers();
            var latlngs = [];
            data.forEach(p => {
                var marker = L.marker([p.latitud, p.longitud]).addTo(layerGroup)
                    .bindPopup(`<b>${p.nombre}</b><br>Tiempo: ${p.tiempoEstimado}<br>Desc: ${p.descripcion}`);
                latlngs.push([p.latitud, p.longitud]);
            });
            if (latlngs.length > 1) {
                L.polyline(latlngs, {color: 'blue'}).addTo(layerGroup);
            }
        });
}

document.getElementById('formAgregar').onsubmit = function(e) {
    e.preventDefault();
    var params = new URLSearchParams({
        nombre: document.getElementById('nombre').value,
        latitud: document.getElementById('lat').value,
        longitud: document.getElementById('lon').value,
        tiempo: document.getElementById('tiempo').value,
        desc: document.getElementById('desc').value
    });
    fetch('/api/agregar', { method: 'POST', body: params })
        .then(() => { 
            cargarMapa(); 
            document.getElementById('formAgregar').reset(); 
        });
};

function eliminarParada() {
    var inputNombre = document.getElementById('nombreEliminar');
    var nombre = inputNombre.value;
    
    if (!nombre) {
        alert("Por favor, ingresa un nombre para eliminar.");
        return;
    }

    fetch('/api/eliminar', { method: 'POST', body: 'nombre=' + encodeURIComponent(nombre) })
    .then(res => res.json())
    .then(data => {
        if (data.status === 'ok') {
            alert('Parada eliminada correctamente.');
            inputNombre.value = ''; 
            cargarMapa(); 
        } else {
            alert('Error: No se encontró la parada.');
        }
    });
}

function calcularDistancia() {
    fetch('/api/distancia')
        .then(res => res.json())
        .then(data => alert('Distancia Total: ' + data.distancia.toFixed(2) + ' km'));
}

function guardar() { 
    fetch('/api/guardar', {method: 'POST'}).then(() => alert('Ruta guardada en JSON.')); 
}

function cargar() { 
    fetch('/api/cargar', {method: 'POST'}).then(() => cargarMapa()); 
}

cargarMapa();