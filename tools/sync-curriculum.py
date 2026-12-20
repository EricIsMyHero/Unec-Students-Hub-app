"""Refresh the bundled curriculum from the generated website catalogue, or check parity."""
import argparse
import json
from pathlib import Path

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser()
parser.add_argument('--check', action='store_true')
parser.add_argument('--site', type=Path, default=root.parent / 'ericismyhero.github.io')
args = parser.parse_args()
catalog = json.loads((args.site / 'data/mobile-catalog.json').read_text())['curriculum']
plans = json.loads((args.site / 'data/curriculum-pdf.json').read_text())['plans']
if set(plans) != set(catalog['CURRICULUM_DATA']) or len(plans) < 25:
    raise SystemExit('Regenerate the complete website catalogue first')
for key, plan in plans.items():
    major = catalog['CURRICULUM_DATA'][key]
    if (catalog['CURRICULUM_CODES'][key]['specialtyCode'] != plan['specialtyCode']
            or major['source']['sha256'] != plan['sha256']
            or not all(major.get(f'semester{i}') for i in range(1, 9))):
        raise SystemExit(f'Invalid curriculum: {key}')
target = root / 'app/src/main/assets/curriculum.json'
if args.check:
    if json.loads(target.read_text()) != catalog:
        raise SystemExit('Android curriculum differs from web')
else:
    target.write_text(json.dumps(catalog, ensure_ascii=False, separators=(',', ':')) + '\n')
print(len(plans), 'curricula')
