<template>
  <div class="flow-designer-page">
    <BpmnDesigner ref="designerRef" />
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, nextTick } from 'vue';
  import { useRoute } from 'vue-router';
  import { message } from 'ant-design-vue';
  import BpmnDesigner from './BpmnDesigner.vue';
  import { getBpmnXml } from '../definition/definition.api';

  const route = useRoute();
  const designerRef = ref<InstanceType<typeof BpmnDesigner>>();

  const DEFAULT_BPMN_XML = `<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
  xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI"
  xmlns:dc="http://www.omg.org/spec/DD/20100524/DC"
  targetNamespace="http://bpmn.io/schema/bpmn"
  id="Definitions_1">
  <process id="Process_1" isExecutable="true">
    <startEvent id="StartEvent_1" />
  </process>
  <bpmndi:BPMNDiagram id="BPMNDiagram_1">
    <bpmndi:BPMNPlane id="BPMNPlane_1" bpmnElement="Process_1">
      <bpmndi:BPMNShape id="_BPMNShape_StartEvent_1" bpmnElement="StartEvent_1">
        <dc:Bounds x="180" y="160" width="36" height="36" />
      </bpmndi:BPMNShape>
    </bpmndi:BPMNPlane>
  </bpmndi:BPMNDiagram>
</definitions>`;

  onMounted(async () => {
    await nextTick();
    const definitionId = route.query.definitionId as string;
    if (definitionId) {
      try {
        const xml = await getBpmnXml(definitionId);
        if (xml) await designerRef.value?.importXML(xml);
      } catch (e: any) {
        message.error('加载流程定义失败: ' + (e.message || e));
      }
    } else {
      await designerRef.value?.importXML(DEFAULT_BPMN_XML);
    }
  });
</script>

<style scoped>
  .flow-designer-page {
    height: 100%;
  }
</style>
