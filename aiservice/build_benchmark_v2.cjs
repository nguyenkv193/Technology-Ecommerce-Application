const fs = require('node:fs')
const {execFileSync} = require('node:child_process')
const d = require('./data/techstore_benchmark.json')
const sql = `select json_agg(t) from (
select p.id,p.name,p.slug,p.description,p.status,p.category_id "categoryId",b.name brand,c.name category,
coalesce((select json_agg(json_build_object('name',a.name,'value',a.value) order by a.id) from product_attributes a where a.product_id=p.id),'[]') attributes
from products p left join brands b on b.id=p.brand_id left join categories c on c.id=p.category_id where p.status='ACTIVE' order by p.id)t`
const productsSnapshot = JSON.parse(execFileSync('docker',['exec','techstore-postgres-17','psql','-XAt','-U','techstore_user','-d','techstore_db','-c',sql],{maxBuffer:32e6}))
const size = xs => new Set(xs).size
const live = new Map(productsSnapshot.map(p => [p.id,p]))
const logs = d.interactions
const users = size(logs.map(i => i.userId))
const pairs = size(logs.map(i => i.userId+'-'+i.productId))
const key = p => p.name.normalize('NFC').trim().toLowerCase()
const diff = d.products.map(p => ({
  ...p, candidates:productsSnapshot.filter(q => key(q) === key(p)).map(q => q.id)
}))
// V1 IDs belong to the scraper. Resolve by unique name or reviewed legacy slug.
const mapping = new Map()
for (const row of diff) {
  let [target] = row.candidates
  if (row.id === 307 && !row.candidates.length &&
      row.name.includes('Antec Atom B550 EC') &&
      live.get(906)?.slug === 'nguon-may-tinh-nhan-hieu-antec-atom-b550-ec-dien-ap-200v-250v-cong-suat-550w' &&
      live.get(906).name.includes('Antec Atom B550 EC 550W')) target = 906
  if (!target || row.candidates.length > 1) throw Error('Review V1 product '+row.id)
  mapping.set(row.id,target)
}
if (size(mapping.values()) !== d.products.length || pairs !== logs.length ||
    logs.some(i => !mapping.has(i.productId) || !i.userId || !(i.score > 0) ||
      !Number.isFinite(Date.parse(i.lastInteractedAt)))) throw Error('Invalid mapping or interactions')
const interactions = logs.map(i=>({...i,productId:mapping.get(i.productId)}))
const products = productsSnapshot.map(({status,...product})=>product)
const dataset = {
  dataset_name:'techstore_benchmark_v2',created_at:new Date(),
  description:'Danh mục ACTIVE từ PostgreSQL, tương tác giả lập V1 ánh xạ theo tên và mã sản phẩm đã đối chiếu.',
  total_products:products.length,total_users:users,total_interactions:interactions.length,
  products,interactions
}
const summary = {products:products.length,users,interactions:interactions.length,
  cold:products.length-size(interactions.map(i=>i.productId)),sparsity:1-pairs/(users*products.length)}
fs.writeFileSync(__dirname+'/data/techstore_benchmark_v2.json',JSON.stringify(dataset,null,2))
fs.writeFileSync(__dirname+'/data/benchmark_v2_mapping.json',JSON.stringify({summary,v1ToV2:Object.fromEntries(mapping)},null,2))
console.log(summary)


