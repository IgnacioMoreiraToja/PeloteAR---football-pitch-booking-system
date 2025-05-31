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
        padding-left: 48px;
        padding-right: 48px;
      }
      .container {
        background-color: white;
        border-radius: 32px 32px 0px 0px;
        box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
        padding: 64px;
        padding-bottom: 0px;
      }
      .header-container {
        padding-top: 64px;
        text-align: center;
        padding-bottom: 32px;
        width: auto;
        margin-left: auto;
        margin-right: auto;
      }
      .header-container h1 {
        font-size: 32px;
        color: #16a34a;
        margin-right: 4px;
        display: inline;
        vertical-align: text-bottom;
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
      .footer {
        padding: 48px 32px 32px 32px;
        height: max-content;
        width: 100%;
        gap: 8px;
        text-align: center;
      }
      .page-icon {
        width: 32px;
        vertical-align: text-bottom;
        height: 32px;
        display: inline-block;
      }
      .page-name {
        font-weight: bolder;
        font-size: 24px;
        display: inline-block;
        color: black;
      }
      .header-container img {
        width: 32px;
        height: 32px;
        color: #16a34a;
        fill: #16a34a;
        stroke: #16a34a;
      }
      .icon-check {
        width: 24px !important;
        height: 24px !important;
        color: #16a34a;
        fill: #16a34a;
        stroke: #16a34a;
        vertical-align: sub;
      }
      .turn-data {
        text-align: center;
        width: 100%;
        margin-top: 16px;
        padding-top: 64px;
        padding-bottom: 64px;
      }
      .align-end {
        text-align: end;
      }
      .align-start {
        text-align: start;
      }
      td {
        width: 50%;
        border: 16px solid transparent;
        border-bottom: none;
        border-top: none;
      }
      .text {
        font-size: 20px;
        color: #16a34a;
        font-weight: bold;
        text-align: center;
      }
      .info-icon {
        height: 64px;
        text-align: center; 
        margin-left: auto;
        margin-right: auto;
        width: 100%;
        object-fit: contain;
      }
      .info-wrapper {
        display: inline-block;
      }
    </style>
  </head>
  <body>
    <div class="background">
      <div class="main-container">
        <div class="header-container">
          <h1>Cancha reservada</h1>
          <img
            src="https://i.postimg.cc/CK1DVBg8/check.png"
            alt="icon"
            border="0" />
        </div>
        <div class="container">
          <p class="complex-description">
            $text
          </p>
          <table class="turn-data">
            <tr>
              <td class="align-end asd">
                <div class="info-wrapper">
                  <img class="info-icon" src="https://i.postimg.cc/Ls5Vn2dJ/check-1.png" />
                  <p class="align-end text">$date</p>
                </div>
              </td>
              <td class="align-start asd">
                <div class="info-wrapper">
                  <img class="info-icon" src="https://i.postimg.cc/gjjwKkDh/check-2.png" />
                  <p class="align-start text">$hour</p>
                </div>
              </td>
            </tr>
          </table>
          <footer class="footer">
            <img
              class="page-icon"
              src="https://i.postimg.cc/cCpQ4DX8/icon.jpg"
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

