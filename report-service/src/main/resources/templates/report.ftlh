<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8" />
  <#include "fragments/styles.ftlh">
</head>
<body>
  <#include "fragments/header.ftlh">
  <p class="meta">Сформовано: ${generatedAt} (${zone})</p>
  <table>
    <thead>
    <tr>
      <th>ID моду</th><th>Назва</th><th>PDF</th><th>Розмір, байт</th>
      <th>Рейтинг</th><th>Оцінок</th><th>Стан</th><th>Оновлено</th>
    </tr>
    </thead>
    <tbody>
    <#list items as item>
    <tr>
      <td>${item.modId?c}</td>
      <td>${item.modName!"—"}</td>
      <td>${item.pdfGenerated?string("Так", "Ні")}</td>
      <td>${item.pdfSizeBytes?c}</td>
      <td>${(item.rating!0)?string["0.00"]}</td>
      <td>${(item.ratingVotes!0)?c}</td>
      <td><#if item.degraded>Частковий<#else>Повний</#if></td>
      <td>${item.createdAt!"—"}</td>
    </tr>
    </#list>
    </tbody>
  </table>
  <section class="summary">
    <h2>Підсумок</h2>
    <p>Звітів: <strong>${reportCount?c}</strong></p>
    <p>Згенеровано PDF: <strong>${pdfCount?c}</strong></p>
    <p>Часткових звітів: <strong>${degradedCount?c}</strong></p>
    <p>Середній рейтинг: <strong>${averageRating}</strong></p>
    <p>Знижка: <strong>${discountLabel}</strong></p>
  </section>
  <#include "fragments/footer.ftlh">
</body>
</html>
