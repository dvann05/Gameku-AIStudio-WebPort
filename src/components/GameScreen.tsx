import React from 'react';
import { saveSlot } from '../data/localStore';
import type { PlayerSave } from '../data/types';
import { useGameEngine } from '../game/useGameEngine';
import { WorldCanvas } from '../game/WorldCanvas';
import { GameHud } from './GameHud';
import {
  BossRaidPanel,
  ChristmasExchangePanel,
  QuestsPanel,
  WardrobePanel,
  WorldMapPanel,
} from './panels/AdventurePanels';
import {
  BuildPanel,
  EstateGatePanel,
  EstateShopPanel,
  HouseActionModal,
  InventoryPanel,
  KioskShopPanel,
  WorkshopPanel,
} from './panels/CoreGamePanels';
import {
  ProfilePanel,
  RankPanel,
  SettingsPanel,
  SocialPanel,
  TradePanel,
} from './panels/SocialAndAccountPanels';

interface GameScreenProps {
  initialSave: PlayerSave;
  onExitToCharacterSelect: () => void;
}

export const GameScreen: React.FC<GameScreenProps> = ({
  initialSave,
  onExitToCharacterSelect,
}) => {
  const game = useGameEngine(initialSave);
  const sim = game.simRef.current;

  const handleSwitchCharacter = () => {
    saveSlot({
      ...game.save,
      playerX: sim.room === 'WORLD' ? Math.round(sim.playerX) : game.save.playerX,
      playerY: sim.room === 'WORLD' ? Math.round(sim.playerY) : game.save.playerY,
    });
    onExitToCharacterSelect();
  };

  const handleExitRoom = () => {
    if (sim.room === 'HOUSE_INTERIOR') {
      game.exitToEstate();
    } else {
      game.exitToWorld();
    }
  };

  return (
    <div className="relative w-full h-full overflow-hidden bg-[#243927]">
      <WorldCanvas
        simRef={game.simRef}
        save={game.save}
        onCanvasTap={() => {
          if (game.activePanel === 'NONE' && sim.placementMode) {
            game.triggerPrimaryAction();
          }
        }}
      />

      <GameHud
        save={game.save}
        settings={game.settings}
        simRef={game.simRef}
        hudTick={game.hudTick}
        toast={game.toast}
        showEventBanner={game.showEventBanner}
        onDismissEventBanner={() => game.setShowEventBanner(false)}
        onOpenPanel={game.setActivePanel}
        onPrimaryAction={game.triggerPrimaryAction}
        onSkill1={() => game.performCombatAttack('skill1')}
        onSkill2={() => game.performCombatAttack('skill2')}
        onQuickConsume={game.quickConsumeKind}
        onCycleSeed={game.cycleSeed}
        onRotatePlacement={game.rotatePlacement}
        onCancelPlacement={game.cancelPlacement}
        onRemoveFurniture={game.removeNearestFurniture}
        onExitRoom={handleExitRoom}
      />

      {game.activePanel === 'INVENTORY' && (
        <InventoryPanel
          save={game.save}
          room={sim.room}
          onClose={() => game.setActivePanel('NONE')}
          onConsume={game.consumeItem}
          onSell={game.sellItem}
          onEquipWeapon={game.equipWeapon}
          onSelectSeed={() => game.cycleSeed()}
          onStartPlacement={game.startPlacementMode}
          onStartCook={(recId) => game.startCraftJob('cooking', recId)}
          onCollectCook={(jobId) => game.collectCraftJob('cooking', jobId)}
        />
      )}

      {game.activePanel === 'BUILD' && (
        <BuildPanel
          save={game.save}
          room={sim.room}
          onClose={() => game.setActivePanel('NONE')}
          onUpgradeHouse={game.upgradeHouse}
          onUpgradeTool={game.upgradeTool}
          onStartPlaceStructure={(type) => game.startPlacementMode('STRUCTURE', type)}
          onEnterEstate={game.enterEstate}
        />
      )}

      {(game.activePanel === 'KIOSK_WEAPON' ||
        game.activePanel === 'KIOSK_SEED' ||
        game.activePanel === 'KIOSK_MAGIC') && (
        <KioskShopPanel
          mode={game.activePanel}
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onBuyItem={game.buyItem}
          onForgeWeapon={game.forgeWeapon}
          onBuyTeleportFx={game.buyOrSelectTeleportFx}
        />
      )}

      {game.activePanel === 'WORKSHOP_WOOD' && (
        <WorkshopPanel
          station="wood"
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onStartJob={(recId) => game.startCraftJob('wood', recId)}
          onCollectJob={(jobId) => game.collectCraftJob('wood', jobId)}
        />
      )}

      {game.activePanel === 'WORKSHOP_STONE' && (
        <WorkshopPanel
          station="stone"
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onStartJob={(recId) => game.startCraftJob('stone', recId)}
          onCollectJob={(jobId) => game.collectCraftJob('stone', jobId)}
        />
      )}

      {game.activePanel === 'ESTATE_GATE' && (
        <EstateGatePanel
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onUnlock={game.unlockEstate}
        />
      )}

      {game.activePanel === 'ESTATE_SHOP' && (
        <EstateShopPanel
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onBuyItem={game.buyItem}
          onBuyLivestock={game.buyLivestock}
        />
      )}

      {game.activePanel === 'HOUSE_ACTION' && (
        <HouseActionModal
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onEnterHouse={game.enterHouseInterior}
          onOpenUpgrade={() => game.setActivePanel('BUILD')}
        />
      )}

      {game.activePanel === 'MAP' && (
        <WorldMapPanel
          playerX={sim.room === 'WORLD' ? sim.playerX : game.save.playerX}
          playerY={sim.room === 'WORLD' ? sim.playerY : game.save.playerY}
          onClose={() => game.setActivePanel('NONE')}
          onTeleport={(x, y, label) => game.teleportTo(x, y, 'WORLD', label)}
          onSetWaypoint={game.setWaypoint}
        />
      )}

      {game.activePanel === 'BOSS_RAID' && (
        <BossRaidPanel
          save={game.save}
          activeBoss={sim.activeBoss}
          onClose={() => game.setActivePanel('NONE')}
          onSummon={game.summonRaidBoss}
          onClaimReward={game.claimBossReward}
        />
      )}

      {game.activePanel === 'QUESTS' && (
        <QuestsPanel
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onClaimQuest={game.claimQuest}
          onClaimLogin={game.claimDailyLogin}
        />
      )}

      {game.activePanel === 'WARDROBE' && (
        <WardrobePanel
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onSelectTier={game.selectCharacterTier}
          onBuyOrEquipCosmetic={game.buyOrEquipCosmetic}
        />
      )}

      {game.activePanel === 'CHRISTMAS' && (
        <ChristmasExchangePanel
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onExchange={game.exchangeChristmasWeapon}
        />
      )}

      {game.activePanel === 'SOCIAL' && (
        <SocialPanel
          save={game.save}
          messages={game.messages}
          onClose={() => game.setActivePanel('NONE')}
          onSendMessage={game.sendVillageMessage}
          onGiftNpc={game.giftNpc}
        />
      )}

      {game.activePanel === 'TRADE' && (
        <TradePanel
          save={game.save}
          trades={game.trades}
          onClose={() => game.setActivePanel('NONE')}
          onBuy={game.buyTradeListing}
          onPost={game.postTradeListing}
        />
      )}

      {game.activePanel === 'RANK' && (
        <RankPanel save={game.save} onClose={() => game.setActivePanel('NONE')} />
      )}

      {game.activePanel === 'PROFILE' && (
        <ProfilePanel
          save={game.save}
          onClose={() => game.setActivePanel('NONE')}
          onAllocateStat={game.allocateStat}
          onRename={game.renameCharacter}
          onSwitchCharacter={handleSwitchCharacter}
        />
      )}

      {game.activePanel === 'SETTINGS' && (
        <SettingsPanel
          settings={game.settings}
          onClose={() => game.setActivePanel('NONE')}
          onUpdate={game.updateSettings}
          onSwitchCharacter={handleSwitchCharacter}
        />
      )}
    </div>
  );
};
