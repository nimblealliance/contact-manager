console.log("Script loaded");


let currentTheme=getTheme();

document.addEventListener("DOMContentLoaded" , () => {
    changeTheme();
});


function changeTheme(){

    changePageTheme(currentTheme,"");


    const changeThemeButton = document.querySelector("#theme_change_button")

    //listen for clicks
    changeThemeButton.addEventListener("click" , (event) => {
        let oldTheme = currentTheme;
        console.log("Theme change button clicked!")

        if (currentTheme === "dark"){
            currentTheme= "light";
        }else{
            currentTheme= "dark";
        }
        changePageTheme(currentTheme,oldTheme);
    });
}


//change the current page theme
function changePageTheme(theme , oldTheme){

    setTheme(currentTheme);

    //remove the current theme
    if(oldTheme){
        document.querySelector("html").classList.remove(oldTheme);
    }
    //add the new theme
    document.querySelector("html").classList.add(theme);

    //change the button text
    document
        .querySelector("#theme_change_button")
        .querySelector("span").textContent = theme == "light" ? "Dark" : "Light";

}



// set theme to localstorage
function setTheme(theme){
    localStorage.setItem("theme",theme);
}


//get theme from localstorage
function getTheme(){
    let theme=localStorage.getItem("theme");
    return theme ? theme : "light";

}