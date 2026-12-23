# Project Reports & Presentations

The [final report](P8_Final_Project_Report.pdf) and [PowerPoint presentation](presentation/P8_Student_Registration_QA.pptx) summarize the testing work for CSE337s. A [PDF version](presentation/P8_Student_Registration_QA.pdf) is available for viewing and printing.

The deck groups the 13 course topics into three sections. In slide show mode, select a topic on slide 2 to jump to it. Select the section name at the top left of a content slide to return to the agenda. PowerPoint includes presenter notes and source references.

### Rebuild the presentation

Run these commands from the repository root with Node.js 20.9 or later and npm installed.

```bash
cd docs/deliverables/08-project-reports/presentation
npm ci
npm run build
```

`build.mjs` generates the PowerPoint from the project logo, application screenshot, manual test captures and the findings recorded in P1–P8. `art.mjs` draws the cover and sunburst. The script uses the P7 comparison for both series in the coverage chart. The speaker notes explain the small difference from the P6 instruction count.

Run `npm run pdf` to rebuild both files with LibreOffice Impress. Set `SOFFICE` to the executable path if necessary. The export uses the local Impress cache when available and falls back to `soffice` on the system path.
