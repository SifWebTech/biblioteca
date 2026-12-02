# Fonte LaTeX da documentação (modelo TG Fatec / ABNT)

Classe abnTeX2 (ABNT NBR 14724:2011). Para gerar o PDF:

```bash
pdflatex BiblioTech-TG
bibtex   BiblioTech-TG
pdflatex BiblioTech-TG
pdflatex BiblioTech-TG
```

- `capitulos/` — texto de cada capítulo e apêndices
- `codigo/` — cópias dos arquivos Java citados e respostas JSON reais usadas nas listagens
- `figuras/` — diagramas (PDF), capturas do Swagger UI e quadros do vídeo de demonstração
- `diagramas/` — fontes Graphviz (`dot -Tpdf arquivo.dot -o ../figuras/arquivo.pdf`)
- `referencias.bib` — referências no formato abntex2cite
