document.addEventListener("DOMContentLoaded", function () {
    const radios = document.querySelectorAll('input[name="methodId"]');
    const qrSection = document.getElementById("qrSection");
    const buttons = document.querySelectorAll('button');
    function updateUI(){
        const selected = document.querySelector('input[name="methodId"]:checked').value;
        if(qrSection){
            if(selected === "1"){
                qrSection.style.display = "none";
            }
        }
    }
    radios.forEach(radio=>{
        radio.addEventListener("change", updateUI);
    });
    updateUI();
});