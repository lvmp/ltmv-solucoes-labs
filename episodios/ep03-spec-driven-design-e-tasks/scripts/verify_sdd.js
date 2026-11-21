import fs from 'node:fs';
import path from 'node:path';

const root = process.cwd();
const specPath = path.join(root, '.agents', 'specs', 'orders-module', 'spec.md');
const tasksPath = path.join(root, '.agents', 'specs', 'orders-module', 'tasks.md');

const errors = [];

if (!fs.existsSync(specPath)) {
  errors.push('Falta .agents/specs/orders-module/spec.md (Spec-Anchored)');
} else {
  const spec = fs.readFileSync(specPath, 'utf-8');
  if (!/Given[\s\S]+When[\s\S]+Then/i.test(spec)) {
    errors.push('spec.md precisa conter criterios de aceite objetivos no formato Given / When / Then');
  }
  if (!/N[aã]o-Objetivos|Non-Goals/i.test(spec)) {
    errors.push('spec.md precisa declarar explicitamente a secao Nao-Objetivos (Non-Goals)');
  }
  if (!/30%/i.test(spec) || !/SHIPPED/i.test(spec)) {
    errors.push('spec.md precisa documentar o teto de desconto (30%) e a regra de bloqueio para SHIPPED');
  }
}

if (!fs.existsSync(tasksPath)) {
  errors.push('Falta .agents/specs/orders-module/tasks.md (Tasks atomicas verificaveis)');
} else {
  const tasks = fs.readFileSync(tasksPath, 'utf-8');
  const checkedTasks = (tasks.match(/- \[x\] T\d+/gi) || []).length;
  if (checkedTasks < 4) {
    errors.push(`tasks.md precisa ter ao menos 4 tasks atomicas concluidas (- [x] T1..T4); encontradas: ${checkedTasks}`);
  }
}

if (errors.length > 0) {
  console.error('❌ SDD REPROVADO:');
  for (const err of errors) {
    console.error(`  - ${err}`);
  }
  process.exit(1);
}

console.log('✅ SDD APROVADO: spec.md (Contrato + Given/When/Then + Nao-Objetivos) e tasks.md validados!');
