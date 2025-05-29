package ar.edu.unq.pelotear.utils

fun getHTML(date: String, hour: String, text: String): String = """ <!DOCTYPE html>
 <html lang="en">
   <head>
     <meta charset="UTF-8" />
     <meta name="viewport" content="width=device-width, initial-scale=1.0" />
     <title>Document</title>
     <link
       rel="stylesheet"
       href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@24,400,0,0&icon_names=calendar_month,check_circle,schedule"
     />
     <style>
       * {
         box-sizing: border-box;
         font-family: Arial, sans-serif;
         font-size: 16px;
         padding: 0;
         margin: 0;
       }
       html {
         height: 100%;
         width: 100%;
       }
       body {
         height: 100%;
         width: 100%;
       }
       .background {
         width: 100%;
         height: min-content;
         background-color: #dcfce7;
       }
       .main-container {
         width: 100%;
         height: 100%;
         display: flex;
         padding-left: 48px;
         padding-right: 48px;
         flex-direction: column;
         display: flex;
         flex-direction: column;
         height: 100%;
         width: 100%;
         align-items: center;
         justify-content: center;
       }
       .container {
         background-color: white;
         height: auto;
         flex-grow: 1;
         display: flex;
         flex-direction: column;
         border-radius: 32px 32px 0px 0px;
         box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
         padding: 64px;
         padding-bottom: 0px;
         min-height: min-content;
       }
       .header-container {
         padding-top: 64px;
         padding-bottom: 64px;
         width: 100%;
         display: flex;
         align-items: center;
         justify-content: center;
       }
       .header-container h1 {
         font-size: 32px;
         color: #16a34a;
         margin-right: 4px;
       }
       .icon-green {
         color: #16a34a;
         font-size: 48px;
       }
       .complex-description {
         font-size: 20px;
         color: #374151;
         margin-bottom: 16px;
         font-weight: bold;
         width: 100%;
         text-align: center;
       }
       .list {
         display: flex;
         gap: 4px;
         margin-top: 32px;
         color: white;
         justify-content: center;
         gap: 16px;
         flex-wrap: wrap;
       }
       .item {
         box-sizing: content-box;
         border-radius: 32px;
         width: max(128px, 20%);
         aspect-ratio: 1 / 1;
         display: flex;
         padding: 32px;
         background-color: #16a34a;
         flex-direction: column;
         justify-content: center;
         align-items: center;
         gap: 4px;
       }
       .item span {
         font-size: 48px;
       }
       .item p {
         font-size: 20px;
         color: white;
         text-align: center;
       }
       .footer {
         padding: 48px 32px 32px 32px;
         flex-grow: 1;
         height: max-content;
         width: 100%;
         display: flex;
         align-items: flex-end;
         justify-content: center;
         gap: 8px;
       }
       .item img {
         color: white;
         fill: white;
         stroke: white;
         width: 32px;
         height: 32px;
       }
       .page-icon {
         width: 32px;
         height: 32px;
         justify-self: flex-end;
       }
       .page-name {
         font-weight: bolder;
         font-size: 24px;
         color: black;
       }
       .header-container img {
         width: 48px;
         height: 48px;
         color: #16a34a;
         fill: #16a34a;
         stroke: #16a34a;
       }
     </style>
   </head>
   <body>
     <div class="background">
       <div class="main-container">
         <div class="header-container">
           <h1>Cancha reservada</h1>
           <img
             src="data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIyNCIgaGVpZ2h0PSIyNCIgdmlld0JveD0iMCAwIDI0IDI0IiBmaWxsPSJub25lIiBzdHJva2U9IiMxNmEzNGEiIHN0cm9rZS13aWR0aD0iMiIgc3Ryb2tlLWxpbmVjYXA9InJvdW5kIiBzdHJva2UtbGluZWpvaW49InJvdW5kIiBjbGFzcz0ibHVjaWRlIGx1Y2lkZS1jaXJjbGUtY2hlY2staWNvbiBsdWNpZGUtY2lyY2xlLWNoZWNrIj48Y2lyY2xlIGN4PSIxMiIgY3k9IjEyIiByPSIxMCIvPjxwYXRoIGQ9Im05IDEyIDIgMiA0LTQiLz48L3N2Zz4="
             alt="Icono de verificación de círculo"
           />
         </div>
         <div class="container">
           <p class="complex-description">
             $text
           </p>
           <ul class="list">
             <li class="item">
               <img src="data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIyNCIgaGVpZ2h0PSIyNCIgdmlld0JveD0iMCAwIDI0IDI0IiBmaWxsPSJub25lIiBzdHJva2U9IiNGRkZGRkYiIHN0cm9rZS13aWR0aD0iMiIgc3Ryb2tlLWxpbmVjYXA9InJvdW5kIiBzdHJva2UtbGluZWpvaW49InJvdW5kIiBjbGFzcz0ibHVjaWRlIGx1Y2lkZS1jbG9jay1pY29uIGx1Y2lkZS1jbG9jayI+PGNpcmNsZSBjeD0iMTIiIGN5PSIxMiIgcj0iMTAiLz48cG9seWxpbmUgcG9pbnRzPSIxMiA2IDEyIDEyIDE2IDE0Ii8+PC9zdmc+"
               />
               <p>Fecha: $date </p>
             </li>
             <li class="item">
               <img src="data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIyNCIgaGVpZ2h0PSIyNCIgdmlld0JveD0iMCAwIDI0IDI0IiBmaWxsPSJub25lIiBzdHJva2U9IiNGRkZGRkYiIHN0cm9rZS13aWR0aD0iMiIgc3Ryb2tlLWxpbmVjYXA9InJvdW5kIiBzdHJva2UtbGluZWpvaW49InJyb3VuZCIgY2xhc3M9Imx1Y2lkZSBsdWNpZGUtY2FsZW5kYXItZGF5cy1pY29uIGx1Y2lkZS1jYWxlbmRhci1kYXlzIj48cGF0aCBkPSJNOCAydjQiLz48cGF0aCBkPSJNMTYgMnY0Ii8+PHJlY3Qgd2lkdGg9IjE4IiBoZWlnaHQ9IjE4IiB4PSIzIiB5PSI0IiByeD0iMiIvPjxwYXRoIGQ9Ik0zIDEwaDE4Ii8+PHBhdGggZD0iTTggMTRoLjAxIi8+PHBhdGggZD0iTTEyIDE0aC4wMSIvPjxwYXRoIGQ9Ik0xNiAxNGguMDEiLz48cGF0aCBkPSJNOCAxOGguMDEiLz48cGF0aCBkPSJNMTIgMThoLjAxIi8+PHBhdGggZD0iTTE2IDE4aC4wMSIvPjwvc3ZnPg=="
               />
               <p>Hora: $hour </p>
             </li>
           </ul>
           <footer class="footer">
             <img
               class="page-icon"
               src="https://i.ibb.co/7ty5pyMD/icon.jpg"
               alt="icon"
               border="0"
             />
             <h2 class="page-name">PeloteAR</h2>
           </footer>
         </div>
       </div>
     </div>
   </body>
 </html>
    
""".trimIndent()

